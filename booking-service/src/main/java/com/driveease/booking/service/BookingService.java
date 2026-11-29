package com.driveease.booking.service;

import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.driveease.booking.client.VehicleClient;
import com.driveease.booking.client.VehicleClient.VehicleResponse;
import com.driveease.booking.entity.Booking;
import com.driveease.booking.repository.BookingRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;
    private final RestClient routeClient;

    // Fare per kilometre (configurable in application.properties)
    @Value("${driveease.fare-per-km:15}")
    private double farePerKm;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleClient vehicleClient) {

        this.bookingRepository = bookingRepository;
        this.vehicleClient = vehicleClient;

        this.routeClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "DriveEase-Project/1.0")
                .build();
    }


    // =========================================================
    // EXISTING RENTAL BOOKING
    // =========================================================

    public Booking createBooking(
            Booking booking,
            String authorizationHeader) {

        if (booking.getStartDate() == null ||
                booking.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        VehicleResponse vehicle =
                vehicleClient.getVehicleById(
                        booking.getVehicleId(),
                        authorizationHeader);

        if (vehicle == null) {
            throw new IllegalArgumentException(
                    "Vehicle not found or Vehicle Service rejected the request");
        }

        if (!vehicle.isAvailable()) {
            throw new IllegalArgumentException(
                    "Vehicle is not available");
        }

        boolean alreadyBooked =
                bookingRepository.existsOverlappingBooking(
                        booking.getVehicleId(),
                        booking.getStartDate(),
                        booking.getEndDate());

        if (alreadyBooked) {
            throw new IllegalArgumentException(
                    "Vehicle is already booked for the selected dates");
        }

        long days = ChronoUnit.DAYS.between(
                booking.getStartDate(),
                booking.getEndDate());

        if (days == 0) {
            days = 1;
        }

        double totalAmount = days * vehicle.getPricePerDay();

        booking.setTotalAmount(totalAmount);
        booking.setStatus("PENDING");

        return bookingRepository.save(booking);
    }


    // =========================================================
    // NEW TASK 1: LOAD BALANCING + TASK 2: FARE CALCULATION
    // CREATE AUTOMATIC TRIP BOOKING
    // =========================================================

    public Booking createTripBooking(
            Booking booking,
            String authorizationHeader) {

        // Validate input
        if (booking.getSource() == null ||
                booking.getSource().isBlank()) {
            throw new IllegalArgumentException("Source is required");
        }

        if (booking.getDestination() == null ||
                booking.getDestination().isBlank()) {
            throw new IllegalArgumentException("Destination is required");
        }

        if (booking.getPassengers() <= 0) {
            throw new IllegalArgumentException(
                    "Passenger count must be greater than zero");
        }

        if (booking.getSource().equalsIgnoreCase(
                booking.getDestination())) {
            throw new IllegalArgumentException(
                    "Source and destination cannot be the same");
        }

        // -----------------------------------------------------
        // STEP 1: Calculate route distance
        // -----------------------------------------------------

        double distanceKm = calculateRoadDistance(
                booking.getSource(),
                booking.getDestination());

        booking.setDistanceKm(distanceKm);

        // -----------------------------------------------------
        // STEP 2: Calculate trip fare
        // -----------------------------------------------------

        double tripCost = distanceKm * farePerKm;

        // Minimum fare
        if (tripCost < 50) {
            tripCost = 50;
        }

        booking.setTripCost(Math.round(tripCost * 100.0) / 100.0);

        // -----------------------------------------------------
        // STEP 3: Get suitable available vehicles
        // -----------------------------------------------------

        List<VehicleResponse> availableVehicles =
                vehicleClient.getAvailableVehicles(
                        booking.getPassengers(),
                        authorizationHeader);

        if (availableVehicles == null ||
                availableVehicles.isEmpty()) {

            throw new IllegalArgumentException(
                    "No suitable vehicles available for this passenger count");
        }

        // -----------------------------------------------------
        // STEP 4: Load balancing
        //
        // Priority:
        // 1. Lowest active trip count
        // 2. Lowest total booking count
        // 3. Smallest vehicle capacity that fits passengers
        // -----------------------------------------------------

        VehicleResponse selectedVehicle =
                availableVehicles.stream()
                        .filter(v -> v.getCapacity() >= booking.getPassengers())
                        .filter(v -> v.getDriverId() != null)
                        .min(
                                Comparator
                                        .comparingLong((VehicleResponse v) ->
                                                bookingRepository.countActiveTripsForVehicle(v.getId()))
                                        .thenComparingLong(v ->
                                                bookingRepository.countTotalBookingsForVehicle(v.getId()))
                                        .thenComparingInt(VehicleResponse::getCapacity)
                        )
                        .orElse(null);

        if (selectedVehicle == null) {
            throw new IllegalArgumentException(
                    "No available vehicle has sufficient capacity and an assigned driver");
        }

        // -----------------------------------------------------
        // STEP 5: Assign vehicle to trip in Vehicle Service
        // -----------------------------------------------------

        VehicleResponse assignedVehicle =
                vehicleClient.assignVehicleToTrip(
                        selectedVehicle.getId(),
                        authorizationHeader);

        if (assignedVehicle == null) {
            throw new IllegalArgumentException(
                    "Vehicle assignment failed. Please try again.");
        }

        // -----------------------------------------------------
        // STEP 6: Store trip booking
        // -----------------------------------------------------

        booking.setVehicleId(assignedVehicle.getId());
        booking.setDriverId(assignedVehicle.getDriverId());
        booking.setStatus("ASSIGNED");

        try {
            return bookingRepository.save(booking);
        } catch (Exception e) {

            // Roll back vehicle availability if booking save fails
            vehicleClient.releaseVehicle(
                    assignedVehicle.getId(),
                    authorizationHeader);

            throw new IllegalArgumentException(
                    "Trip booking could not be saved");
        }
    }


    // =========================================================
    // DISTANCE CALCULATION
    // GEOCODING + ROAD ROUTING
    // =========================================================

    private double calculateRoadDistance(
            String source,
            String destination) {

        try {

            // Get coordinates for source
            GeocodeResult sourceLocation =
                    geocode(source);

            // Get coordinates for destination
            GeocodeResult destinationLocation =
                    geocode(destination);

            if (sourceLocation == null ||
                    destinationLocation == null) {

                throw new IllegalArgumentException(
                        "Unable to find source or destination location");
            }

            // OSRM uses longitude,latitude order
            String routeUrl =
                    "https://router.project-osrm.org/route/v1/driving/"
                            + sourceLocation.getLon() + ","
                            + sourceLocation.getLat() + ";"
                            + destinationLocation.getLon() + ","
                            + destinationLocation.getLat()
                            + "?overview=false";

            RestClient osrmClient = RestClient.builder().build();

            RouteResponse routeResponse =
                    osrmClient.get()
                            .uri(routeUrl)
                            .retrieve()
                            .body(RouteResponse.class);

            if (routeResponse == null ||
                    routeResponse.getRoutes() == null ||
                    routeResponse.getRoutes().isEmpty()) {

                throw new IllegalArgumentException(
                        "Unable to calculate route distance");
            }

            // OSRM distance is in metres
            double distanceMeters =
                    routeResponse.getRoutes().get(0).getDistance();

            return distanceMeters / 1000.0;

        } catch (RestClientException e) {

            throw new IllegalArgumentException(
                    "Distance service is unavailable. Please try again later.");
        }
    }


    // =========================================================
    // GEOCODING
    // SOURCE / DESTINATION NAME TO LATITUDE & LONGITUDE
    // =========================================================

    private GeocodeResult geocode(String place) {

        try {

            List<GeocodeResult> results =
                    routeClient.get()
                            .uri(uriBuilder -> uriBuilder
                                    .path("/search")
                                    .queryParam("q", place)
                                    .queryParam("format", "json")
                                    .queryParam("limit", 1)
                                    .build())
                            .retrieve()
                            .body(new ParameterizedTypeReference<List<GeocodeResult>>() {});

            if (results == null || results.isEmpty()) {
                return null;
            }

            return results.get(0);

        } catch (RestClientException e) {
            return null;
        }
    }


    // =========================================================
    // TASK 3: TRACKING
    // START TRIP
    // =========================================================

    public Booking startTrip(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return null;
        }

        if (!"ASSIGNED".equals(booking.getStatus())) {
            throw new IllegalArgumentException(
                    "Only ASSIGNED trips can be started");
        }

        booking.setStatus("IN_PROGRESS");

        return bookingRepository.save(booking);
    }


    // =========================================================
    // TASK 3: TRACKING
    // UPDATE GPS LOCATION
    // =========================================================

    public Booking updateTracking(
            Long bookingId,
            double latitude,
            double longitude) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return null;
        }

        if (!"IN_PROGRESS".equals(booking.getStatus())) {
            throw new IllegalArgumentException(
                    "Tracking updates are allowed only for IN_PROGRESS trips");
        }

        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException(
                    "Latitude must be between -90 and 90");
        }

        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException(
                    "Longitude must be between -180 and 180");
        }

        booking.setCurrentLatitude(latitude);
        booking.setCurrentLongitude(longitude);

        return bookingRepository.save(booking);
    }


    // =========================================================
    // TASK 3: TRACKING
    // GET CURRENT TRACKING LOCATION
    // =========================================================

    public Booking getTracking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return null;
        }

        if (booking.getVehicleId() == null) {
            throw new IllegalArgumentException(
                    "This booking does not have an assigned vehicle");
        }

        return booking;
    }


    // =========================================================
    // COMPLETE TRIP AND RELEASE VEHICLE
    // =========================================================

    public Booking completeTrip(
            Long bookingId,
            String authorizationHeader) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return null;
        }

        if (!"IN_PROGRESS".equals(booking.getStatus())) {
            throw new IllegalArgumentException(
                    "Only IN_PROGRESS trips can be completed");
        }

        booking.setStatus("COMPLETED");

        Booking savedBooking = bookingRepository.save(booking);

        // Release the vehicle for the next trip
        vehicleClient.releaseVehicle(
                booking.getVehicleId(),
                authorizationHeader);

        return savedBooking;
    }


    // =========================================================
    // EXISTING BOOKING METHODS
    // =========================================================

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getBookingsByVehicleId(Long vehicleId) {
        return bookingRepository.findByVehicleId(vehicleId);
    }


    // =========================================================
    // CANCEL BOOKING
    // =========================================================

    public Booking cancelBooking(
            Long bookingId,
            Long userId) {

        Optional<Booking> existingBooking =
                bookingRepository.findById(bookingId);

        if (existingBooking.isEmpty()) {
            return null;
        }

        Booking booking = existingBooking.get();

        if (!booking.getUserId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You are not allowed to cancel this booking");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new IllegalArgumentException(
                    "Booking is already cancelled");
        }

        booking.setStatus("CANCELLED");

        return bookingRepository.save(booking);
    }


    // =========================================================
    // EXISTING OWNER BOOKING LIST
    // =========================================================

    public List<Booking> getBookingsForOwner(
            Long ownerId,
            String authorizationHeader) {

        List<Booking> allBookings =
                bookingRepository.findAll();

        return allBookings.stream()
                .filter(booking -> booking.getVehicleId() != null)
                .filter(booking -> {

                    VehicleResponse vehicle =
                            vehicleClient.getVehicleById(
                                    booking.getVehicleId(),
                                    authorizationHeader);

                    return vehicle != null
                            && vehicle.getUserId() != null
                            && vehicle.getUserId().equals(ownerId);
                })
                .toList();
    }


    // =========================================================
    // EXISTING OWNER BOOKING STATUS UPDATE
    // =========================================================

    public Booking updateBookingStatus(
            Long bookingId,
            Long ownerId,
            String authorizationHeader,
            String newStatus) {

        Optional<Booking> existingBooking =
                bookingRepository.findById(bookingId);

        if (existingBooking.isEmpty()) {
            return null;
        }

        Booking booking = existingBooking.get();

        VehicleResponse vehicle =
                vehicleClient.getVehicleById(
                        booking.getVehicleId(),
                        authorizationHeader);

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found");
        }

        if (vehicle.getUserId() == null ||
                !vehicle.getUserId().equals(ownerId)) {

            throw new IllegalArgumentException(
                    "You are not allowed to manage this booking");
        }

        if (!"PENDING".equals(booking.getStatus())) {
            throw new IllegalArgumentException(
                    "Only PENDING bookings can be updated");
        }

        booking.setStatus(newStatus);

        return bookingRepository.save(booking);
    }


    // =========================================================
    // GEOCODING RESPONSE DTO
    // =========================================================

    public static class GeocodeResult {

        private String lat;
        private String lon;

        public String getLat() {
            return lat;
        }

        public void setLat(String lat) {
            this.lat = lat;
        }

        public String getLon() {
            return lon;
        }

        public void setLon(String lon) {
            this.lon = lon;
        }
    }


    // =========================================================
    // OSRM ROUTE RESPONSE DTO
    // =========================================================

    public static class RouteResponse {

        private List<Route> routes;

        public List<Route> getRoutes() {
            return routes;
        }

        public void setRoutes(List<Route> routes) {
            this.routes = routes;
        }
    }


    public static class Route {

        private double distance;

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }
    }
}
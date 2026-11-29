package com.driveease.booking.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.driveease.booking.entity.Booking;
import com.driveease.booking.service.BookingService;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // =====================================================
    // CREATE RENTAL BOOKING
    // =====================================================

    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication,
            @RequestBody BookingRequest request) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setVehicleId(request.getVehicleId());
            booking.setStartDate(request.getStartDate());
            booking.setEndDate(request.getEndDate());

            Booking savedBooking = bookingService.createBooking(
                    booking,
                    authorizationHeader
            );

            return new ResponseEntity<>(savedBooking, HttpStatus.CREATED);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // GET ALL BOOKINGS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {

        return ResponseEntity.ok(
                bookingService.getAllBookings()
        );
    }

    // =====================================================
    // GET BOOKING BY ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Optional<Booking> booking =
                    bookingService.getBookingById(id);

            if (booking.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!booking.get().getUserId().equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("You are not allowed to view this booking");
            }

            return ResponseEntity.ok(booking.get());

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");
        }
    }

    // =====================================================
    // GET MY BOOKINGS
    // =====================================================

    @GetMapping("/my")
    public ResponseEntity<?> getMyBookings(
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            return ResponseEntity.ok(
                    bookingService.getBookingsByUserId(userId)
            );

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");
        }
    }

    // =====================================================
    // GET OWNER BOOKINGS
    // =====================================================

    @GetMapping("/owner")
    public ResponseEntity<?> getOwnerBookings(
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long ownerId = getAuthenticatedUserId(authentication);

            return ResponseEntity.ok(
                    bookingService.getBookingsForOwner(
                            ownerId,
                            authorizationHeader
                    )
            );

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");
        }
    }

    // =====================================================
    // CONFIRM BOOKING
    // =====================================================

    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmBooking(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long ownerId = getAuthenticatedUserId(authentication);

            Booking confirmedBooking =
                    bookingService.updateBookingStatus(
                            id,
                            ownerId,
                            authorizationHeader,
                            "CONFIRMED"
                    );

            if (confirmedBooking == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(confirmedBooking);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // REJECT BOOKING
    // =====================================================

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectBooking(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long ownerId = getAuthenticatedUserId(authentication);

            Booking rejectedBooking =
                    bookingService.updateBookingStatus(
                            id,
                            ownerId,
                            authorizationHeader,
                            "REJECTED"
                    );

            if (rejectedBooking == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(rejectedBooking);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // GET BOOKINGS BY VEHICLE
    // =====================================================

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<Booking>> getBookingsByVehicleId(
            @PathVariable Long vehicleId) {

        return ResponseEntity.ok(
                bookingService.getBookingsByVehicleId(vehicleId)
        );
    }

    // =====================================================
    // CANCEL BOOKING
    // =====================================================

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Booking cancelledBooking =
                    bookingService.cancelBooking(id, userId);

            if (cancelledBooking != null) {
                return ResponseEntity.ok(cancelledBooking);
            }

            return ResponseEntity.notFound().build();

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // CREATE TRIP BOOKING
    // =====================================================

    @PostMapping("/trip")
    public ResponseEntity<?> createTripBooking(
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication,
            @RequestBody TripRequest request) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setSource(request.getSource());
            booking.setDestination(request.getDestination());
            booking.setPassengers(request.getPassengers());

            Booking savedBooking =
                    bookingService.createTripBooking(
                            booking,
                            authorizationHeader
                    );

            return new ResponseEntity<>(
                    savedBooking,
                    HttpStatus.CREATED
            );

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // START TRIP
    // =====================================================

    @PutMapping("/{id}/start")
    public ResponseEntity<?> startTrip(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Optional<Booking> existingBooking =
                    bookingService.getBookingById(id);

            if (existingBooking.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!existingBooking.get().getUserId().equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("You are not allowed to start this trip");
            }

            Booking booking = bookingService.startTrip(id);

            if (booking == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(booking);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // UPDATE VEHICLE TRACKING
    // =====================================================

    @PutMapping("/{id}/tracking")
    public ResponseEntity<?> updateTracking(
            @PathVariable Long id,
            @RequestBody TrackingRequest request,
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Optional<Booking> existingBooking =
                    bookingService.getBookingById(id);

            if (existingBooking.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!existingBooking.get().getUserId().equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("You are not allowed to update this trip tracking");
            }

            Booking booking = bookingService.updateTracking(
                    id,
                    request.getLatitude(),
                    request.getLongitude()
            );

            if (booking == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(booking);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // GET CURRENT TRIP TRACKING
    // =====================================================

    @GetMapping("/{id}/tracking")
    public ResponseEntity<?> getTracking(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Optional<Booking> existingBooking =
                    bookingService.getBookingById(id);

            if (existingBooking.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!existingBooking.get().getUserId().equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("You are not allowed to view this trip tracking");
            }

            Booking booking = bookingService.getTracking(id);

            if (booking == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(booking);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // COMPLETE TRIP
    // =====================================================

    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeTrip(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long userId = getAuthenticatedUserId(authentication);

            Optional<Booking> existingBooking =
                    bookingService.getBookingById(id);

            if (existingBooking.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!existingBooking.get().getUserId().equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("You are not allowed to complete this trip");
            }

            Booking booking = bookingService.completeTrip(
                    id,
                    authorizationHeader
            );

            if (booking == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(booking);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // =====================================================
    // AUTHENTICATION HELPER
    // =====================================================

    private Long getAuthenticatedUserId(Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().isBlank()) {

            throw new NumberFormatException(
                    "User is not authenticated"
            );
        }

        return Long.parseLong(authentication.getName());
    }

    // =====================================================
    // RENTAL BOOKING REQUEST
    // =====================================================

    public static class BookingRequest {

        private Long vehicleId;
        private LocalDate startDate;
        private LocalDate endDate;

        public BookingRequest() {
        }

        public Long getVehicleId() {
            return vehicleId;
        }

        public void setVehicleId(Long vehicleId) {
            this.vehicleId = vehicleId;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }
    }

    // =====================================================
    // TRIP REQUEST
    // =====================================================

    public static class TripRequest {

        private String source;
        private String destination;
        private int passengers;

        public TripRequest() {
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public String getDestination() {
            return destination;
        }

        public void setDestination(String destination) {
            this.destination = destination;
        }

        public int getPassengers() {
            return passengers;
        }

        public void setPassengers(int passengers) {
            this.passengers = passengers;
        }
    }

    // =====================================================
    // TRACKING REQUEST
    // =====================================================

    public static class TrackingRequest {

        private double latitude;
        private double longitude;

        public TrackingRequest() {
        }

        public double getLatitude() {
            return latitude;
        }

        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }

        public double getLongitude() {
            return longitude;
        }

        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
    }
}
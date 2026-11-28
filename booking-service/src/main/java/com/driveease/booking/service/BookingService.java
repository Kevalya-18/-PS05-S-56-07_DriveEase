package com.driveease.booking.service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.driveease.booking.client.VehicleClient;
import com.driveease.booking.client.VehicleClient.VehicleResponse;
import com.driveease.booking.entity.Booking;
import com.driveease.booking.repository.BookingRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;

    public BookingService(
            BookingRepository bookingRepository,
            VehicleClient vehicleClient) {

        this.bookingRepository = bookingRepository;
        this.vehicleClient = vehicleClient;
    }

    public Booking createBooking(
            Booking booking,
            String authorizationHeader) {

        if (booking.getStartDate() == null ||
                booking.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (booking.getEndDate()
                .isBefore(booking.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        VehicleResponse vehicle =
                vehicleClient.getVehicleById(
                        booking.getVehicleId(),
                        authorizationHeader
                );

        if (vehicle == null) {

            throw new IllegalArgumentException(
                    "Vehicle not found or Vehicle Service rejected the request"
            );
        }

        if (!vehicle.isAvailable()) {

            throw new IllegalArgumentException(
                    "Vehicle is not available"
            );
        }

        boolean alreadyBooked =
                bookingRepository.existsOverlappingBooking(
                        booking.getVehicleId(),
                        booking.getStartDate(),
                        booking.getEndDate()
                );

        if (alreadyBooked) {

            throw new IllegalArgumentException(
                    "Vehicle is already booked for the selected dates"
            );
        }

        long days = ChronoUnit.DAYS.between(
                booking.getStartDate(),
                booking.getEndDate()
        );

        if (days == 0) {
            days = 1;
        }

        double totalAmount =
                days * vehicle.getPricePerDay();

        booking.setTotalAmount(totalAmount);

        booking.setStatus("PENDING");

        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {

        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {

        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByUserId(Long userId) {

        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getBookingsByVehicleId(
            Long vehicleId) {

        return bookingRepository.findByVehicleId(vehicleId);
    }

    public Booking cancelBooking(
            Long bookingId,
            Long userId) {

        Optional<Booking> existingBooking =
                bookingRepository.findById(bookingId);

        if (existingBooking.isEmpty()) {
            return null;
        }

        Booking booking =
                existingBooking.get();

        if (!booking.getUserId().equals(userId)) {

            throw new IllegalArgumentException(
                    "You are not allowed to cancel this booking"
            );
        }

        if ("CANCELLED".equals(
                booking.getStatus())) {

            throw new IllegalArgumentException(
                    "Booking is already cancelled"
            );
        }

        booking.setStatus("CANCELLED");

        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsForOwner(
            Long ownerId,
            String authorizationHeader) {

        List<Booking> allBookings =
                bookingRepository.findAll();

        return allBookings.stream()
                .filter(booking -> {

                    VehicleResponse vehicle =
                            vehicleClient.getVehicleById(
                                    booking.getVehicleId(),
                                    authorizationHeader
                            );

                    return vehicle != null
                            && vehicle.getUserId() != null
                            && vehicle.getUserId().equals(ownerId);
                })
                .toList();
    }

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

        Booking booking =
                existingBooking.get();

        VehicleResponse vehicle =
                vehicleClient.getVehicleById(
                        booking.getVehicleId(),
                        authorizationHeader
                );

        if (vehicle == null) {

            throw new IllegalArgumentException(
                    "Vehicle not found"
            );
        }

        if (vehicle.getUserId() == null ||
                !vehicle.getUserId().equals(ownerId)) {

            throw new IllegalArgumentException(
                    "You are not allowed to manage this booking"
            );
        }

        if (!"PENDING".equals(
                booking.getStatus())) {

            throw new IllegalArgumentException(
                    "Only PENDING bookings can be updated"
            );
        }

        booking.setStatus(newStatus);

        return bookingRepository.save(booking);
    }
}
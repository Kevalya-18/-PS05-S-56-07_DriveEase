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

    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication,
            @RequestBody BookingRequest request) {

        try {

            Long userId = Long.parseLong(
                    authentication.getName()
            );

            Booking booking = new Booking();

            booking.setUserId(userId);

            booking.setVehicleId(
                    request.getVehicleId()
            );

            booking.setStartDate(
                    request.getStartDate()
            );

            booking.setEndDate(
                    request.getEndDate()
            );

            Booking savedBooking =
                    bookingService.createBooking(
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

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {

        return ResponseEntity.ok(
                bookingService.getAllBookings()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Long userId = Long.parseLong(
                    authentication.getName()
            );

            Optional<Booking> booking =
                    bookingService.getBookingById(id);

            if (booking.isEmpty()) {

                return ResponseEntity
                        .notFound()
                        .build();
            }

            if (!booking.get()
                    .getUserId()
                    .equals(userId)) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(
                                "You are not allowed to view this booking"
                        );
            }

            return ResponseEntity.ok(
                    booking.get()
            );

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyBookings(
            Authentication authentication) {

        try {

            Long userId = Long.parseLong(
                    authentication.getName()
            );

            return ResponseEntity.ok(
                    bookingService.getBookingsByUserId(userId)
            );

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");
        }
    }

    @GetMapping("/owner")
    public ResponseEntity<?> getOwnerBookings(
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long ownerId = Long.parseLong(
                    authentication.getName()
            );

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

    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmBooking(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long ownerId = Long.parseLong(
                    authentication.getName()
            );

            Booking confirmedBooking =
                    bookingService.updateBookingStatus(
                            id,
                            ownerId,
                            authorizationHeader,
                            "CONFIRMED"
                    );

            if (confirmedBooking == null) {

                return ResponseEntity
                        .notFound()
                        .build();
            }

            return ResponseEntity.ok(
                    confirmedBooking
            );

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

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectBooking(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader,
            Authentication authentication) {

        try {

            Long ownerId = Long.parseLong(
                    authentication.getName()
            );

            Booking rejectedBooking =
                    bookingService.updateBookingStatus(
                            id,
                            ownerId,
                            authorizationHeader,
                            "REJECTED"
                    );

            if (rejectedBooking == null) {

                return ResponseEntity
                        .notFound()
                        .build();
            }

            return ResponseEntity.ok(
                    rejectedBooking
            );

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

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<Booking>> getBookingsByVehicleId(
            @PathVariable Long vehicleId) {

        return ResponseEntity.ok(
                bookingService.getBookingsByVehicleId(vehicleId)
        );
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Long userId = Long.parseLong(
                    authentication.getName()
            );

            Booking cancelledBooking =
                    bookingService.cancelBooking(
                            id,
                            userId
                    );

            if (cancelledBooking != null) {

                return ResponseEntity.ok(
                        cancelledBooking
                );
            }

            return ResponseEntity
                    .notFound()
                    .build();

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

        public void setStartDate(
                LocalDate startDate) {

            this.startDate = startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public void setEndDate(
                LocalDate endDate) {

            this.endDate = endDate;
        }
    }
}
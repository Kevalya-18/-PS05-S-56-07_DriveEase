package com.driveease.booking.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.driveease.booking.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Get all bookings made by a user
    List<Booking> findByUserId(Long userId);

    // Get all bookings for a vehicle
    List<Booking> findByVehicleId(Long vehicleId);

    // Check whether a vehicle is already booked
    // during the requested date range.
    //
    // CANCELLED bookings are ignored.
    @Query("""
        SELECT COUNT(b) > 0
        FROM Booking b
        WHERE b.vehicleId = :vehicleId
        AND b.status <> 'CANCELLED'
        AND b.startDate <= :endDate
        AND b.endDate >= :startDate
    """)
    boolean existsOverlappingBooking(
            @Param("vehicleId") Long vehicleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
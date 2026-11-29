package com.driveease.booking.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.driveease.booking.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByVehicleId(Long vehicleId);

    // Check overlapping rental bookings
    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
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

    // Count active trips
    @Query("""
            SELECT COUNT(b)
            FROM Booking b
            WHERE b.vehicleId = :vehicleId
            AND b.status IN ('BOOKED', 'ASSIGNED', 'IN_PROGRESS')
            """)
    long countActiveTripsForVehicle(
            @Param("vehicleId") Long vehicleId
    );

    // Count all non-cancelled bookings
    @Query("""
            SELECT COUNT(b)
            FROM Booking b
            WHERE b.vehicleId = :vehicleId
            AND b.status <> 'CANCELLED'
            """)
    long countTotalBookingsForVehicle(
            @Param("vehicleId") Long vehicleId
    );

    // Get active trips for a vehicle
    @Query("""
            SELECT b
            FROM Booking b
            WHERE b.vehicleId = :vehicleId
            AND b.status IN ('BOOKED', 'ASSIGNED', 'IN_PROGRESS')
            """)
    List<Booking> findActiveTripsForVehicle(
            @Param("vehicleId") Long vehicleId
    );

    // Get all trips currently in progress
    @Query("""
            SELECT b
            FROM Booking b
            WHERE b.status = 'IN_PROGRESS'
            """)
    List<Booking> findInProgressTrips();
}
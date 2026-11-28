package com.driveease.management.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.driveease.management.client.BookingClient;
import com.driveease.management.client.BookingClient.BookingResponse;
import com.driveease.management.client.UserClient;
import com.driveease.management.client.UserClient.UserResponse;
import com.driveease.management.client.VehicleClient;
import com.driveease.management.client.VehicleClient.VehicleResponse;
import com.driveease.management.entity.AdminAction;
import com.driveease.management.repository.AdminActionRepository;

@Service
public class ManagementService {

    private final AdminActionRepository adminActionRepository;
    private final UserClient userClient;
    private final VehicleClient vehicleClient;
    private final BookingClient bookingClient;

    public ManagementService(
            AdminActionRepository adminActionRepository,
            UserClient userClient,
            VehicleClient vehicleClient,
            BookingClient bookingClient) {

        this.adminActionRepository =
                adminActionRepository;

        this.userClient = userClient;
        this.vehicleClient = vehicleClient;
        this.bookingClient = bookingClient;
    }

    public AdminAction recordAction(
            Long adminId,
            String action,
            String targetType,
            Long targetId) {

        AdminAction adminAction =
                new AdminAction(
                        adminId,
                        action,
                        targetType,
                        targetId
                );

        return adminActionRepository.save(
                adminAction
        );
    }

    public List<AdminAction> getAllActions() {

        return adminActionRepository.findAll();
    }

    public List<AdminAction> getActionsByAdmin(
            Long adminId) {

        return adminActionRepository
                .findByAdminId(adminId);
    }

    public List<UserResponse> getAllUsers(
            String authorizationHeader) {

        return userClient.getAllUsers(
                authorizationHeader
        );
    }

    public List<VehicleResponse> getAllVehicles(
            String authorizationHeader) {

        return vehicleClient.getAllVehicles(
                authorizationHeader
        );
    }

    public List<BookingResponse> getAllBookings(
            String authorizationHeader) {

        return bookingClient.getAllBookings(
                authorizationHeader
        );
    }

    public Map<String, Object> getDashboardStatistics(
            String authorizationHeader) {

        List<UserResponse> users =
                userClient.getAllUsers(
                        authorizationHeader
                );

        List<VehicleResponse> vehicles =
                vehicleClient.getAllVehicles(
                        authorizationHeader
                );

        List<BookingResponse> bookings =
                bookingClient.getAllBookings(
                        authorizationHeader
                );

        long pendingBookings =
                bookings.stream()
                        .filter(b ->
                                "PENDING".equals(
                                        b.getStatus()
                                ))
                        .count();

        long confirmedBookings =
                bookings.stream()
                        .filter(b ->
                                "CONFIRMED".equals(
                                        b.getStatus()
                                ))
                        .count();

        long rejectedBookings =
                bookings.stream()
                        .filter(b ->
                                "REJECTED".equals(
                                        b.getStatus()
                                ))
                        .count();

        long cancelledBookings =
                bookings.stream()
                        .filter(b ->
                                "CANCELLED".equals(
                                        b.getStatus()
                                ))
                        .count();

        long availableVehicles =
                vehicles.stream()
                        .filter(VehicleResponse::isAvailable)
                        .count();

        Map<String, Object> statistics =
                new HashMap<>();

        statistics.put(
                "totalUsers",
                users.size()
        );

        statistics.put(
                "totalVehicles",
                vehicles.size()
        );

        statistics.put(
                "availableVehicles",
                availableVehicles
        );

        statistics.put(
                "totalBookings",
                bookings.size()
        );

        statistics.put(
                "pendingBookings",
                pendingBookings
        );

        statistics.put(
                "confirmedBookings",
                confirmedBookings
        );

        statistics.put(
                "rejectedBookings",
                rejectedBookings
        );

        statistics.put(
                "cancelledBookings",
                cancelledBookings
        );

        return statistics;
    }
}
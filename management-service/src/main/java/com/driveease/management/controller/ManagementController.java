package com.driveease.management.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.driveease.management.client.BookingClient.BookingResponse;
import com.driveease.management.client.UserClient.UserResponse;
import com.driveease.management.client.VehicleClient.VehicleResponse;
import com.driveease.management.entity.AdminAction;
import com.driveease.management.service.ManagementService;

@RestController
@RequestMapping("/management")
public class ManagementController {

    private final ManagementService managementService;

    public ManagementController(
            ManagementService managementService) {

        this.managementService =
                managementService;
    }

    @PostMapping("/actions")
    public ResponseEntity<AdminAction> recordAction(
            Authentication authentication,
            @RequestBody AdminActionRequest request) {

        Long adminId = Long.parseLong(
                authentication.getName()
        );

        AdminAction action =
                managementService.recordAction(
                        adminId,
                        request.getAction(),
                        request.getTargetType(),
                        request.getTargetId()
                );

        return ResponseEntity.ok(action);
    }

    @GetMapping("/actions")
    public ResponseEntity<List<AdminAction>>
            getAllActions() {

        return ResponseEntity.ok(
                managementService.getAllActions()
        );
    }

    @GetMapping("/actions/my")
    public ResponseEntity<List<AdminAction>>
            getMyActions(
                    Authentication authentication) {

        Long adminId = Long.parseLong(
                authentication.getName()
        );

        return ResponseEntity.ok(
                managementService
                        .getActionsByAdmin(adminId)
        );
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>>
            getAllUsers(
                    @RequestHeader("Authorization")
                    String authorizationHeader) {

        return ResponseEntity.ok(
                managementService.getAllUsers(
                        authorizationHeader
                )
        );
    }

    @GetMapping("/vehicles")
    public ResponseEntity<List<VehicleResponse>>
            getAllVehicles(
                    @RequestHeader("Authorization")
                    String authorizationHeader) {

        return ResponseEntity.ok(
                managementService.getAllVehicles(
                        authorizationHeader
                )
        );
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>>
            getAllBookings(
                    @RequestHeader("Authorization")
                    String authorizationHeader) {

        return ResponseEntity.ok(
                managementService.getAllBookings(
                        authorizationHeader
                )
        );
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>>
            getDashboard(
                    @RequestHeader("Authorization")
                    String authorizationHeader) {

        return ResponseEntity.ok(
                managementService
                        .getDashboardStatistics(
                                authorizationHeader
                        )
        );
    }

    public static class AdminActionRequest {

        private String action;

        private String targetType;

        private Long targetId;

        public AdminActionRequest() {
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getTargetType() {
            return targetType;
        }

        public void setTargetType(
                String targetType) {

            this.targetType = targetType;
        }

        public Long getTargetId() {
            return targetId;
        }

        public void setTargetId(Long targetId) {
            this.targetId = targetId;
        }
    }
}
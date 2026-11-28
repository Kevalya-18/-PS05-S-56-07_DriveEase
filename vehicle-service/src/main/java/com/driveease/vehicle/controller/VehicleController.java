package com.driveease.vehicle.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.driveease.vehicle.entity.Vehicle;
import com.driveease.vehicle.service.VehicleService;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // =========================================================
    // GET ALL VEHICLES
    // =========================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<List<Vehicle>> getAllVehicles() {

        return ResponseEntity.ok(
                vehicleService.getAllVehicles()
        );
    }


    // =========================================================
    // GET VEHICLE BY ID
    // =========================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<Vehicle> getVehicleById(
            @PathVariable Long id) {

        Optional<Vehicle> vehicle =
                vehicleService.getVehicleById(id);

        if (vehicle.isPresent()) {
            return ResponseEntity.ok(
                    vehicle.get()
            );
        }

        return ResponseEntity.notFound().build();
    }


    // =========================================================
    // GET VEHICLES BY OWNER
    // =========================================================

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<List<Vehicle>> getVehiclesByUserId(
            @PathVariable Long userId) {

        List<Vehicle> vehicles =
                vehicleService.getVehiclesByUserId(userId);

        return ResponseEntity.ok(vehicles);
    }


    // =========================================================
    // ADD VEHICLE
    // OWNER / STAFF / ADMIN
    // =========================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> addVehicle(
            @RequestBody Vehicle vehicle,
            Authentication authentication) {

        try {

            String role =
                    authentication.getAuthorities()
                            .stream()
                            .map(authority ->
                                    authority.getAuthority())
                            .findFirst()
                            .orElse("");

            /*
             * OWNER can only create a vehicle
             * for their own user ID.
             *
             * STAFF and ADMIN can create
             * vehicles for any user.
             */

            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(
                                authentication.getName()
                        );

                vehicle.setUserId(ownerId);
            }

            Vehicle savedVehicle =
                    vehicleService.addVehicle(vehicle);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedVehicle);

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            "Invalid user information in JWT"
                    );

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }


    // =========================================================
    // UPDATE VEHICLE
    // OWNER / STAFF / ADMIN
    // =========================================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> updateVehicle(
            @PathVariable Long id,
            @RequestBody Vehicle vehicle,
            Authentication authentication) {

        try {

            Optional<Vehicle> existingVehicle =
                    vehicleService.getVehicleById(id);

            if (existingVehicle.isEmpty()) {
                return ResponseEntity
                        .notFound()
                        .build();
            }

            String role =
                    authentication.getAuthorities()
                            .stream()
                            .map(authority ->
                                    authority.getAuthority())
                            .findFirst()
                            .orElse("");

            /*
             * OWNER can only update
             * their own vehicle.
             */

            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(
                                authentication.getName()
                        );

                Long existingOwnerId =
                        existingVehicle
                                .get()
                                .getUserId();

                if (!ownerId.equals(existingOwnerId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(
                                    "You are not allowed to update this vehicle"
                            );
                }

                vehicle.setUserId(ownerId);
            }

            Vehicle updatedVehicle =
                    vehicleService.updateVehicle(
                            id,
                            vehicle
                    );

            if (updatedVehicle != null) {
                return ResponseEntity.ok(
                        updatedVehicle
                );
            }

            return ResponseEntity
                    .notFound()
                    .build();

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            "Invalid user information in JWT"
                    );

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }


    // =========================================================
    // DELETE VEHICLE
    // OWNER / STAFF / ADMIN
    // =========================================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> deleteVehicle(
            @PathVariable Long id,
            Authentication authentication) {

        try {

            Optional<Vehicle> existingVehicle =
                    vehicleService.getVehicleById(id);

            if (existingVehicle.isEmpty()) {

                return ResponseEntity
                        .notFound()
                        .build();
            }

            String role =
                    authentication.getAuthorities()
                            .stream()
                            .map(authority ->
                                    authority.getAuthority())
                            .findFirst()
                            .orElse("");

            /*
             * OWNER can only delete
             * their own vehicle.
             */

            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(
                                authentication.getName()
                        );

                Long existingOwnerId =
                        existingVehicle
                                .get()
                                .getUserId();

                if (!ownerId.equals(existingOwnerId)) {

                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body(
                                    "You are not allowed to delete this vehicle"
                            );
                }
            }

            boolean deleted =
                    vehicleService.deleteVehicle(id);

            if (deleted) {

                return ResponseEntity.ok(
                        "Vehicle deleted successfully"
                );
            }

            return ResponseEntity
                    .notFound()
                    .build();

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            "Invalid user information in JWT"
                    );

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            e.getMessage()
                    );
        }
    }
}
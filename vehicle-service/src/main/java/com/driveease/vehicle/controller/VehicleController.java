package com.driveease.vehicle.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;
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
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    // =========================================================
    // GET VEHICLE BY ID
    // =========================================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<Vehicle> getVehicleById(@PathVariable Long id) {

        Optional<Vehicle> vehicle = vehicleService.getVehicleById(id);

        if (vehicle.isPresent()) {
            return ResponseEntity.ok(vehicle.get());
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
    // GET AVAILABLE VEHICLES FOR PASSENGERS
    // =========================================================

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<List<Vehicle>> getAvailableVehicles(
            @RequestParam int passengers) {

        if (passengers <= 0) {
            return ResponseEntity.badRequest().build();
        }

        List<Vehicle> vehicles =
                vehicleService.getAvailableVehicles(passengers);

        return ResponseEntity.ok(vehicles);
    }

    // =========================================================
    // FIND BEST VEHICLE - LOAD BALANCING
    // =========================================================

    @GetMapping("/best-match")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> findBestVehicle(
            @RequestParam int passengers) {

        if (passengers <= 0) {
            return ResponseEntity.badRequest()
                    .body("Passenger count must be greater than zero");
        }

        Vehicle vehicle =
                vehicleService.findBestVehicle(passengers);

        if (vehicle == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No suitable vehicle available");
        }

        return ResponseEntity.ok(vehicle);
    }

    // =========================================================
    // ASSIGN DRIVER TO VEHICLE
    // =========================================================

    @PutMapping("/{vehicleId}/assign-driver")
    @PreAuthorize("hasAnyRole('OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> assignDriver(
            @PathVariable Long vehicleId,
            @RequestParam Long driverId,
            Authentication authentication) {

        try {

            Optional<Vehicle> existingVehicle =
                    vehicleService.getVehicleById(vehicleId);

            if (existingVehicle.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            String role = authentication.getAuthorities()
                    .stream()
                    .map(authority -> authority.getAuthority())
                    .findFirst()
                    .orElse("");

            // OWNER can assign a driver only to their own vehicle
            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(authentication.getName());

                Long vehicleOwnerId =
                        existingVehicle.get().getUserId();

                if (!ownerId.equals(vehicleOwnerId)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("You cannot assign a driver to this vehicle");
                }
            }

            Vehicle updatedVehicle =
                    vehicleService.assignDriver(vehicleId, driverId);

            if (updatedVehicle == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updatedVehicle);

        } catch (NumberFormatException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    // =========================================================
    // ASSIGN VEHICLE TO TRIP
    // =========================================================

    @PutMapping("/{vehicleId}/assign-trip")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> assignVehicleToTrip(
            @PathVariable Long vehicleId) {

        try {

            Vehicle vehicle =
                    vehicleService.assignVehicleToTrip(vehicleId);

            if (vehicle == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(vehicle);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    // =========================================================
    // RELEASE VEHICLE AFTER TRIP
    // =========================================================

    @PutMapping("/{vehicleId}/release")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> releaseVehicle(
            @PathVariable Long vehicleId) {

        Vehicle vehicle =
                vehicleService.releaseVehicle(vehicleId);

        if (vehicle == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(vehicle);
    }

    // =========================================================
    // ADD VEHICLE
    // OWNER / STAFF / ADMIN
    // =========================================================
    @Value("${server.port}")
    private String serverPort;

    @GetMapping("/instance")
    public Map<String, String> getInstance() {
        return Map.of(
            "service", "Vehicle Service",
            "port", serverPort,
            "message", "Request handled by this instance"
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'STAFF', 'ADMIN')")
    public ResponseEntity<?> addVehicle(
            @RequestBody Vehicle vehicle,
            Authentication authentication) {

        try {

            String role = authentication.getAuthorities()
                    .stream()
                    .map(authority -> authority.getAuthority())
                    .findFirst()
                    .orElse("");

            // OWNER can create a vehicle only for themselves
            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(authentication.getName());

                vehicle.setUserId(ownerId);
            }

            Vehicle savedVehicle =
                    vehicleService.addVehicle(vehicle);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedVehicle);

        } catch (NumberFormatException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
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
                return ResponseEntity.notFound().build();
            }

            String role = authentication.getAuthorities()
                    .stream()
                    .map(authority -> authority.getAuthority())
                    .findFirst()
                    .orElse("");

            // OWNER can update only their own vehicle
            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(authentication.getName());

                Long existingOwnerId =
                        existingVehicle.get().getUserId();

                if (!ownerId.equals(existingOwnerId)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("You are not allowed to update this vehicle");
                }

                vehicle.setUserId(ownerId);
            }

            Vehicle updatedVehicle =
                    vehicleService.updateVehicle(id, vehicle);

            if (updatedVehicle != null) {
                return ResponseEntity.ok(updatedVehicle);
            }

            return ResponseEntity.notFound().build();

        } catch (NumberFormatException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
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
                return ResponseEntity.notFound().build();
            }

            String role = authentication.getAuthorities()
                    .stream()
                    .map(authority -> authority.getAuthority())
                    .findFirst()
                    .orElse("");

            // OWNER can delete only their own vehicle
            if ("ROLE_OWNER".equals(role)) {

                Long ownerId =
                        Long.parseLong(authentication.getName());

                Long existingOwnerId =
                        existingVehicle.get().getUserId();

                if (!ownerId.equals(existingOwnerId)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("You are not allowed to delete this vehicle");
                }
            }

            boolean deleted =
                    vehicleService.deleteVehicle(id);

            if (deleted) {
                return ResponseEntity.ok("Vehicle deleted successfully");
            }

            return ResponseEntity.notFound().build();

        } catch (NumberFormatException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
        
    }
}
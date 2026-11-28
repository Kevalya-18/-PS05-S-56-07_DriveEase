package com.driveease.management.controller;

import com.driveease.management.entity.SupportRequest;
import com.driveease.management.service.SupportService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/management/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(
            SupportService supportService) {

        this.supportService = supportService;
    }

    // CUSTOMER: create support request
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> createRequest(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        try {

            Long customerId =
                    Long.parseLong(
                            authentication.getName()
                    );

            String subject =
                    request.get("subject");

            String message =
                    request.get("message");

            SupportRequest saved =
                    supportService.createRequest(
                            customerId,
                            subject,
                            message
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(saved);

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

    // CUSTOMER: view own support requests
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getMyRequests(
            Authentication authentication) {

        try {

            Long customerId =
                    Long.parseLong(
                            authentication.getName()
                    );

            return ResponseEntity.ok(
                    supportService.getCustomerRequests(
                            customerId
                    )
            );

        } catch (NumberFormatException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid user information in JWT");
        }
    }

    // STAFF / ADMIN: view all support requests
    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<List<SupportRequest>>
            getAllRequests() {

        return ResponseEntity.ok(
                supportService.getAllRequests()
        );
    }

    // STAFF / ADMIN: respond and update status
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<?> respondToRequest(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        try {

            String response =
                    request.get("response");

            String status =
                    request.get("status");

            SupportRequest updated =
                    supportService.respondToRequest(
                            id,
                            response,
                            status
                    );

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }
}
package com.driveease.management.service;

import com.driveease.management.entity.SupportRequest;
import com.driveease.management.repository.SupportRequestRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupportService {

    private final SupportRequestRepository repository;

    public SupportService(
            SupportRequestRepository repository) {

        this.repository = repository;
    }

    // CUSTOMER
    public SupportRequest createRequest(
            Long customerId,
            String subject,
            String message) {

        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Subject is required"
            );
        }

        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Message is required"
            );
        }

        SupportRequest request =
                new SupportRequest();

        request.setCustomerId(customerId);
        request.setSubject(subject.trim());
        request.setMessage(message.trim());
        request.setStatus("OPEN");

        return repository.save(request);
    }

    // CUSTOMER
    public List<SupportRequest> getCustomerRequests(
            Long customerId) {

        return repository
                .findByCustomerIdOrderByCreatedAtDesc(
                        customerId
                );
    }

    // STAFF / ADMIN
    public List<SupportRequest> getAllRequests() {

        return repository
                .findAllByOrderByCreatedAtDesc();
    }

    // STAFF / ADMIN
    public SupportRequest respondToRequest(
            Long id,
            String response,
            String status) {

        SupportRequest request =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Support request not found"
                                )
                        );

        if (response != null &&
                !response.trim().isEmpty()) {

            request.setResponse(
                    response.trim()
            );
        }

        if (status != null &&
                !status.trim().isEmpty()) {

            if (!status.equals("OPEN") &&
                    !status.equals("IN_PROGRESS") &&
                    !status.equals("RESOLVED")) {

                throw new IllegalArgumentException(
                        "Invalid support status"
                );
            }

            request.setStatus(status);
        }

        return repository.save(request);
    }
}
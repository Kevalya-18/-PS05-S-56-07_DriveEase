package com.driveease.management.service;

import com.driveease.management.entity.SupportRequest;
import com.driveease.management.repository.SupportRequestRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class SupportService {

    private final SupportRequestRepository repository;

    public SupportService(SupportRequestRepository repository) {
        this.repository = repository;
    }

    // CUSTOMER: Create support request
    public SupportRequest createRequest(
            Long customerId,
            String subject,
            String message) {

        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID is required"
            );
        }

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

        SupportRequest request = new SupportRequest();

        request.setCustomerId(customerId);
        request.setSubject(subject.trim());
        request.setMessage(message.trim());
        request.setStatus("OPEN");

        return repository.save(request);
    }

    // CUSTOMER: View own requests
    public List<SupportRequest> getCustomerRequests(
            Long customerId) {

        return repository
                .findByCustomerIdOrderByCreatedAtDesc(
                        customerId
                );
    }

    // STAFF / ADMIN: View all requests
    public List<SupportRequest> getAllRequests() {

        return repository
                .findAllByOrderByCreatedAtDesc();
    }

    // STAFF / ADMIN: Respond to a request
    public SupportRequest respondToRequest(
            Long id,
            String response,
            String status) {

        SupportRequest request =
                repository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Support request not found"
                                )
                        );

        boolean hasResponse =
                response != null &&
                !response.trim().isEmpty();

        boolean hasStatus =
                status != null &&
                !status.trim().isEmpty();

        if (!hasResponse && !hasStatus) {
            throw new IllegalArgumentException(
                    "Provide a response or status update"
            );
        }

        if (hasResponse) {
            request.setResponse(response.trim());
        }

        if (hasStatus) {

            String normalizedStatus =
                    status.trim().toUpperCase(Locale.ROOT);

            if (!normalizedStatus.equals("OPEN") &&
                    !normalizedStatus.equals("IN_PROGRESS") &&
                    !normalizedStatus.equals("RESOLVED")) {

                throw new IllegalArgumentException(
                        "Invalid support status. "
                        + "Allowed: OPEN, IN_PROGRESS, RESOLVED"
                );
            }

            request.setStatus(normalizedStatus);
        }

        return repository.save(request);
    }
}
package com.driveease.management.repository;

import com.driveease.management.entity.SupportRequest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportRequestRepository
        extends JpaRepository<SupportRequest, Long> {

    List<SupportRequest> findByCustomerIdOrderByCreatedAtDesc(
            Long customerId
    );

    List<SupportRequest> findAllByOrderByCreatedAtDesc();
}
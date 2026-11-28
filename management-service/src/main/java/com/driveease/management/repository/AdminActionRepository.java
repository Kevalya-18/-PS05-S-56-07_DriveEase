package com.driveease.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.driveease.management.entity.AdminAction;

public interface AdminActionRepository
        extends JpaRepository<AdminAction, Long> {

    List<AdminAction> findByAdminId(Long adminId);
}
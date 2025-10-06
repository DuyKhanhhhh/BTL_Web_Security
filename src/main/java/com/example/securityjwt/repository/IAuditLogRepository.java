package com.example.securityjwt.repository;

import com.example.securityjwt.module.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IAuditLogRepository extends JpaRepository<AuditLog, Long> {
}
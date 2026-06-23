package com.stackly.ajss.repository;

import com.stackly.ajss.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository
        extends JpaRepository<AuditLog,Long> {
}

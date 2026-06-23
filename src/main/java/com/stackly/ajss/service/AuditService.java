package com.stackly.ajss.service;

import com.stackly.ajss.entity.AuditLog;
import com.stackly.ajss.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;

    public void log(
            String username,
            String action
    ) {

        repository.save(
                AuditLog.builder()
                        .username(username)
                        .action(action)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}

package com.example.securityjwt.service;

import com.example.securityjwt.module.AuditLog;
import com.example.securityjwt.repository.IAuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuditService {
    private final IAuditLogRepository repo;
    public AuditService(IAuditLogRepository repo){ this.repo = repo; }

    public void log(String username, String action, String details){
        AuditLog a = AuditLog.builder().username(username).action(action).details(details).timestamp(Instant.now()).build();
        repo.save(a);
    }
}

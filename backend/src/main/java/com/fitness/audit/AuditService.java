package com.fitness.audit;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuditService {
    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void log(String username, String action, String resource, String details) {
        repository.save(new AuditLog(username, action, resource, details));
    }

    public List<AuditLog> getLogs(String username) {
        return username != null ?
            repository.findByUsernameOrderByTimestampDesc(username) :
            repository.findAll();
    }
}

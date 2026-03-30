package com.fitness.audit;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin
public class AuditController {
    private final AuditService service;

    public AuditController(AuditService service) {
        this.service = service;
    }

    @GetMapping
    public List<AuditLog> getLogs(Authentication auth) {
        String role = auth.getAuthorities().stream().findFirst().map(a -> a.getAuthority()).orElse("");
        return role.contains("ADMIN") ? service.getLogs(null) : service.getLogs(auth.getName());
    }
}

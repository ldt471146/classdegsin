package com.fitness.controller;

import com.fitness.entity.FitnessData;
import com.fitness.service.FitnessDataService;
import com.fitness.validation.ValidationResult;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/data")
@CrossOrigin
public class FitnessDataController {
    private final FitnessDataService service;

    public FitnessDataController(FitnessDataService service) {
        this.service = service;
    }

    @PostMapping("/collect")
    public ResponseEntity<?> collect(@RequestBody FitnessData data) {
        ValidationResult result = service.save(data);
        if (result.isSuccess()) {
            return ResponseEntity.ok(Map.of("success", true));
        }
        return ResponseEntity.badRequest().body(Map.of("success", false, "errors", result.getErrors()));
    }

    @GetMapping("/query")
    public List<FitnessData> query(@RequestParam String q, Authentication auth) {
        String role = auth.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority).orElse("");
        String username = auth.getName();
        return service.queryByRole(q, role.replace("ROLE_", ""), username);
    }

    @GetMapping("/advanced-query")
    public List<FitnessData> advancedQuery(
        @RequestParam(required = false) String studentId,
        @RequestParam(required = false) String classId,
        @RequestParam(required = false) String testItem,
        Authentication auth,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        String role = auth.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority).orElse("");
        return service.advancedQueryByRole(studentId, classId, testItem, startDate, endDate, role.replace("ROLE_", ""), auth.getName());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(Authentication auth) {
        String role = auth.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority).orElse("");
        return service.getStatsByRole(role.replace("ROLE_", ""), auth.getName());
    }

    @GetMapping("/trend")
    public Map<String, Object> trend(
        Authentication auth,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        String role = auth.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority).orElse("");
        return service.getTrendAnalysisByRole(start, end, role.replace("ROLE_", ""), auth.getName());
    }

    @GetMapping("/analysis-summary")
    public Map<String, Object> analysisSummary(Authentication auth) {
        String role = auth.getAuthorities().stream().findFirst().map(GrantedAuthority::getAuthority).orElse("");
        return service.getAnalysisSummaryByRole(role.replace("ROLE_", ""), auth.getName());
    }
}

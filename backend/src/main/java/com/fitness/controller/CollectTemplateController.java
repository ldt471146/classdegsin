package com.fitness.controller;

import com.fitness.entity.CollectTemplate;
import com.fitness.service.CollectTemplateService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collect-templates")
@CrossOrigin
public class CollectTemplateController {
    private final CollectTemplateService service;

    public CollectTemplateController(CollectTemplateService service) {
        this.service = service;
    }

    @GetMapping
    public List<CollectTemplate> list(Authentication authentication) {
        return service.listByOwner(authentication.getName());
    }

    @PostMapping
    public CollectTemplate create(Authentication authentication, @RequestBody CollectTemplate template) {
        return service.create(authentication.getName(), template);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(Authentication authentication, @PathVariable Long id, @RequestBody CollectTemplate template) {
        try {
            return ResponseEntity.ok(service.update(authentication.getName(), id, template));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication authentication, @PathVariable Long id) {
        try {
            service.delete(authentication.getName(), id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }
}

package com.fitness.controller;

import com.fitness.entity.TestItem;
import com.fitness.service.TestItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-items")
@CrossOrigin
public class TestItemController {
    private final TestItemService service;

    public TestItemController(TestItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<TestItem> list(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream().anyMatch(item -> "ROLE_ADMIN".equals(item.getAuthority()));
        return admin ? service.listAll() : service.listEnabled();
    }

    @PostMapping
    public TestItem create(@RequestBody TestItem item) {
        return service.create(item);
    }

    @PutMapping("/{id}")
    public TestItem update(@PathVariable Long id, @RequestBody TestItem item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
}

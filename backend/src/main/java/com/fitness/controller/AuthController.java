package com.fitness.controller;

import com.fitness.entity.User;
import com.fitness.service.AuthService;
import com.fitness.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        Map<String, Object> result;
        try {
            result = authService.authenticate(
                credentials.get("username"),
                credentials.get("password")
            );
        } catch (IllegalStateException exception) {
            return ResponseEntity.status(403).body(Map.of("error", exception.getMessage()));
        }

        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.status(401).body(Map.of("error", "认证失败"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User created = userService.create(user);
            return ResponseEntity.ok(Map.of("success", true, "userId", created.getId(), "approvalStatus", created.getApprovalStatus()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "注册失败: " + e.getMessage()));
        }
    }
}

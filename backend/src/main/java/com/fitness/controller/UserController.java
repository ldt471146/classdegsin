package com.fitness.controller;

import com.fitness.entity.User;
import com.fitness.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {
    private final UserService userService;

    @Value("${app.upload.avatar-dir:uploads/avatars}")
    private String avatarDir;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<User> list() {
        return userService.findAll();
    }

    @GetMapping("/students")
    public List<User> listStudents() {
        return userService.findAllStudents();
    }

    @GetMapping("/student-profile")
    public ResponseEntity<?> getStudentProfile(@RequestParam String studentId) {
        try {
            return ResponseEntity.ok(userService.getStudentProfileByStudentId(studentId));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }

    @PostMapping
    public User create(@RequestBody User user) {
        return userService.create(user);
    }

    @GetMapping("/profile")
    public User profile(Authentication authentication) {
        return userService.getProfile(authentication.getName());
    }

    @PutMapping("/profile")
    public User updateProfile(Authentication authentication, @RequestBody User user) {
        return userService.updateProfile(authentication.getName(), user);
    }

    @PostMapping(value = "/profile/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadAvatar(Authentication authentication, @ModelAttribute("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "请选择头像文件"));
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "avatar.png" : file.getOriginalFilename());
        String extension = originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf('.'))
                : ".png";

        Path uploadPath = Paths.get(avatarDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String fileName = authentication.getName() + "-" + UUID.randomUUID() + extension;
        Path targetFile = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);

        String avatarUrl = "/uploads/avatars/" + fileName;
        User user = userService.updateAvatar(authentication.getName(), avatarUrl);
        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl, "user", user));
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User user) {
        return userService.update(id, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/approve")
    public User approve(@PathVariable Long id) {
        return userService.approve(id);
    }
}

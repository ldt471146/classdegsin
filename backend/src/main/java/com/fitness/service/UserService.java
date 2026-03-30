package com.fitness.service;

import com.fitness.entity.RoleEnum;
import com.fitness.entity.User;
import com.fitness.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<User> findAllStudents() {
        return userRepository.findByRoleOrderByStudentIdAsc(RoleEnum.STUDENT);
    }

    public User create(User user) {
        String username = normalizeUsername(user.getUsername());
        if (username == null) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(RoleEnum.STUDENT);
        }
        user.setApprovalStatus(resolveApprovalStatus(user));
        return userRepository.save(user);
    }

    public User update(Long id, User user) {
        User existing = userRepository.findById(id).orElseThrow();
        String username = normalizeUsername(user.getUsername());
        if (username != null && userRepository.existsByUsernameAndIdNot(username, id)) {
            throw new IllegalArgumentException("用户名已存在");
        }

        existing.setUsername(username != null ? username : existing.getUsername());
        existing.setRealName(user.getRealName());
        existing.setRole(user.getRole() != null ? user.getRole() : existing.getRole());
        existing.setStudentId(user.getStudentId());
        existing.setClassId(user.getClassId());
        existing.setCollege(user.getCollege());
        existing.setGender(user.getGender());
        if (user.getApprovalStatus() != null && !user.getApprovalStatus().isBlank()) {
            existing.setApprovalStatus(user.getApprovalStatus());
        }
        if (user.getAvatarUrl() != null && !user.getAvatarUrl().isBlank()) {
            existing.setAvatarUrl(user.getAvatarUrl());
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(existing);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User getProfile(String username) {
        return userRepository.findByUsername(username).orElseThrow();
    }

    public User getStudentProfileByStudentId(String studentId) {
        String normalizedStudentId = normalizeStudentId(studentId);
        if (normalizedStudentId == null) {
            throw new IllegalArgumentException("学号不能为空");
        }
        return userRepository.findByStudentIdAndRole(normalizedStudentId, RoleEnum.STUDENT)
                .orElseThrow(() -> new IllegalArgumentException("未找到对应学号的学生信息"));
    }

    public User updateProfile(String username, User user) {
        User existing = userRepository.findByUsername(username).orElseThrow();
        existing.setRealName(user.getRealName());
        existing.setStudentId(user.getStudentId());
        existing.setClassId(user.getClassId());
        existing.setCollege(user.getCollege());
        existing.setGender(user.getGender());
        return userRepository.save(existing);
    }

    public User updateAvatar(String username, String avatarUrl) {
        User existing = userRepository.findByUsername(username).orElseThrow();
        existing.setAvatarUrl(avatarUrl);
        return userRepository.save(existing);
    }

    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    public User approve(Long id) {
        User existing = userRepository.findById(id).orElseThrow();
        existing.setApprovalStatus("APPROVED");
        return userRepository.save(existing);
    }

    private String resolveApprovalStatus(User user) {
        if (user.getApprovalStatus() != null && !user.getApprovalStatus().isBlank()) {
            return user.getApprovalStatus();
        }
        return user.getRole() == RoleEnum.TEACHER ? "PENDING" : "APPROVED";
    }

    private String normalizeUsername(String username) {
        if (username == null) {
            return null;
        }

        String normalized = username.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized.toLowerCase(Locale.ROOT);
    }

    private String normalizeStudentId(String studentId) {
        if (studentId == null) {
            return null;
        }
        String normalized = studentId.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}

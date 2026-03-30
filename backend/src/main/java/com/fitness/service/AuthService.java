package com.fitness.service;

import com.fitness.entity.User;
import com.fitness.repository.UserRepository;
import com.fitness.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public Map<String, Object> authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
            User user = userOpt.get();
            if (user.getRole() == com.fitness.entity.RoleEnum.TEACHER && "PENDING".equalsIgnoreCase(user.getApprovalStatus())) {
                throw new IllegalStateException("教师账号正在等待管理员审核");
            }
            String token = jwtTokenProvider.createToken(username, user.getRole().name());
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("role", user.getRole());
            userInfo.put("realName", user.getRealName());
            userInfo.put("studentId", user.getStudentId());
            userInfo.put("classId", user.getClassId());
            userInfo.put("college", user.getCollege());
            userInfo.put("gender", user.getGender());
            userInfo.put("avatarUrl", user.getAvatarUrl());
            userInfo.put("approvalStatus", user.getApprovalStatus());
            return Map.of("token", token, "user", userInfo);
        }
        return null;
    }
}

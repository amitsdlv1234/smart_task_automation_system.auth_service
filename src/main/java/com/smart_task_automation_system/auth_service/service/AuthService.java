package com.smart_task_automation_system.auth_service.service;

import com.smart_task_automation_system.auth_service.dto.AuthRequest;
import com.smart_task_automation_system.auth_service.dto.AuthResponse;
import com.smart_task_automation_system.auth_service.entity.User;
import com.smart_task_automation_system.auth_service.repository.UserRepository;
import com.smart_task_automation_system.auth_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String register(AuthRequest req) {

        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            return "User already exists";
        }

        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("USER")
                .build();

        userRepository.save(user);

        return "User registered successfully";
    }

    public AuthResponse login(AuthRequest req) {

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        return new AuthResponse(token);
    }
}

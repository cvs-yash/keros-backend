package com.keros.keros_backend.Service;

import com.keros.keros_backend.DTO.Request.LoginRequest;
import com.keros.keros_backend.DTO.Request.RegisterRequest;
import com.keros.keros_backend.DTO.Response.AuthResponse;
import com.keros.keros_backend.Model.User;
import com.keros.keros_backend.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public AuthResponse register(RegisterRequest req) {

        // Check duplicates
        if (userRepository.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email already in use");

        if (userRepository.existsByUsername(req.getUsername()))
            throw new RuntimeException("Username already taken");

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .displayName(req.getDisplayName() != null
                        ? req.getDisplayName()
                        : req.getUsername())
                .isActive(true)
                .build();

        User saved = userRepository.save(user);
        return toResponse(saved, "Registration successful");
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash()))
            throw new RuntimeException("Invalid email or password");

        if (!user.isActive())
            throw new RuntimeException("Account is disabled");

        return toResponse(user, "Login successful");
    }

    private AuthResponse toResponse(User user, String message) {
        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .message(message)
                .build();
    }
}
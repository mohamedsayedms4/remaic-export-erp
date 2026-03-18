package com.erp.service;

import com.erp.dto.request.LoginRequest;
import com.erp.dto.response.AuthResponse;
import com.erp.entity.User;
import com.erp.repository.UserRepository;
import com.erp.security.JwtUtil;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("🔐 Attempting login for user: {}", request.getUsername());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        log.info("✅ User authenticated successfully: {}", user.getUsername());

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());

        String accessToken  = jwtUtil.generateAccessToken(user.getUsername(), claims);
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        List<Map<String, String>> globalRoles = user.getUserRoles().stream()
                .filter(ur -> "GLOBAL".equals(ur.getEntityType()))
                .map(ur -> Map.of("name", ur.getRole().getName()))
                .collect(Collectors.toList());

        List<Map<String, String>> roles = user.getUserRoles().stream()
                .map(ur -> Map.of(
                    "name", ur.getRole().getName(),
                    "entityType", ur.getEntityType() != null ? ur.getEntityType() : "GLOBAL"
                ))
                .collect(Collectors.toList());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .email(user.getEmail())
                .globalRoles(globalRoles)
                .roles(roles)
                .build();
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        User user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());

        String newAccess  = jwtUtil.generateAccessToken(user.getUsername(), claims);
        String newRefresh = jwtUtil.generateRefreshToken(user.getUsername());

        user.setRefreshToken(newRefresh);
        userRepository.save(user);

        List<Map<String, String>> globalRoles = user.getUserRoles().stream()
                .filter(ur -> "GLOBAL".equals(ur.getEntityType()))
                .map(ur -> Map.of("name", ur.getRole().getName()))
                .collect(Collectors.toList());

        List<Map<String, String>> roles = user.getUserRoles().stream()
                .map(ur -> Map.of(
                    "name", ur.getRole().getName(),
                    "entityType", ur.getEntityType() != null ? ur.getEntityType() : "GLOBAL"
                ))
                .collect(Collectors.toList());

        return AuthResponse.builder()
                .accessToken(newAccess)
                .refreshToken(newRefresh)
                .username(user.getUsername())
                .email(user.getEmail())
                .globalRoles(globalRoles)
                .roles(roles)
                .build();
    }

    public User registerUser(String username, String email, String password) {
        log.info("👤 Registering new user: {} ({})", username, email);
        if (userRepository.existsByUsername(username)) {
            log.warn("❌ Registration failed: Username {} already exists", username);
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            log.warn("❌ Registration failed: Email {} already exists", email);
            throw new RuntimeException("Email already exists");
        }

        User saved = userRepository.save(User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .isActive(true)
                .build());
        log.info("✅ User registered successfully with ID: {}", saved.getId());
        return saved;
    }
}

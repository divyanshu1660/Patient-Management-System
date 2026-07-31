package com.example.authservice.auth;

import java.time.Instant;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.authservice.auth.dto.AuthResponse;
import com.example.authservice.auth.dto.LoginRequest;
import com.example.authservice.auth.dto.RegisterRequest;
import com.example.authservice.jwt.JwtService;
import com.example.authservice.shared.DuplicateResourceException;
import com.example.authservice.shared.InvalidCredentialsException;
import com.example.authservice.user.UserAccount;
import com.example.authservice.user.UserAccountRepository;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userAccountRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User with email already exists: " + email);
        }

        UserAccount user = new UserAccount(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password())
        );

        UserAccount savedUser = userAccountRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return toResponse(savedUser, token);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        UserAccount user = userAccountRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);
        return toResponse(user, token);
    }

    private AuthResponse toResponse(UserAccount user, String token) {
        Instant expiresAt = jwtService.getExpirationTime(token);
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                "Bearer",
                token,
                expiresAt
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

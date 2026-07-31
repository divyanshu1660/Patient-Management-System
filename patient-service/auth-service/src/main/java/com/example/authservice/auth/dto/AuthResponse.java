package com.example.authservice.auth.dto;

import java.time.Instant;

public record AuthResponse(
        Long userId,
        String name,
        String email,
        String tokenType,
        String accessToken,
        Instant expiresAt
) {
}

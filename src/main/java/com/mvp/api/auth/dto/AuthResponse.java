package com.mvp.api.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds
) {}

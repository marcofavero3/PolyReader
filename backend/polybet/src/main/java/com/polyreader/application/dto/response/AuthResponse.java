package com.polyreader.application.dto.response;

/**
 * DTO de resposta para /register e /login.
 * Inclui dados do usuário e ambos os tokens.
 */
public record AuthResponse(
        String userId,
        String email,
        String displayName,
        String accessToken,
        String refreshToken,
        long expiresIn
) {}

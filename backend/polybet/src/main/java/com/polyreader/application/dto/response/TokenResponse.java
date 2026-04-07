package com.polyreader.application.dto.response;

/**
 * DTO de resposta para /refresh — retorna apenas os novos tokens.
 */
public record TokenResponse(
        String accessToken,
        String refreshToken,
        long expiresIn
) {}

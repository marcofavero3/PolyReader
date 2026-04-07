package com.polyreader.application.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para POST /api/v1/auth/refresh.
 */
public record RefreshTokenRequest(

        @NotBlank(message = "Refresh token é obrigatório")
        String refreshToken
) {}

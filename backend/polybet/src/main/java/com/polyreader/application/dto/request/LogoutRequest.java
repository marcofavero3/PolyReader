package com.polyreader.application.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para POST /api/v1/auth/logout.
 */
public record LogoutRequest(

        @NotBlank(message = "Refresh token é obrigatório")
        String refreshToken
) {}

package com.polyreader.application.dto.response;

import com.polyreader.domain.valueobject.UserRole;

import java.time.Instant;
import java.util.UUID;

/** Response do perfil do usuário autenticado. */
public record UserProfileResponse(
        UUID id,
        String email,
        String displayName,
        UserRole role,
        Instant createdAt
) {}

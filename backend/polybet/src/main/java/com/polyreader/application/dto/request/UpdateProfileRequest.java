package com.polyreader.application.dto.request;

import jakarta.validation.constraints.Size;

/** Request para atualização de perfil do usuário. Todos os campos são opcionais. */
public record UpdateProfileRequest(
        @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
        String displayName
) {}

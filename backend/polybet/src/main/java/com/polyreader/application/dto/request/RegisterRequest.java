package com.polyreader.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para o endpoint POST /api/v1/auth/register.
 *
 * <p>Usa Java Records para imutabilidade.
 * A validação Bean Validation acontece na camada presentation (@Valid no controller),
 * antes de chegar no use case.
 *
 * <p><b>Regra de senha:</b> mínimo 8 chars, 1 maiúscula, 1 número.
 */
public record RegisterRequest(

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d).+$",
                message = "Senha deve conter pelo menos 1 letra maiúscula e 1 número"
        )
        String password,

        @NotBlank(message = "Nome de exibição é obrigatório")
        @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
        String displayName
) {}

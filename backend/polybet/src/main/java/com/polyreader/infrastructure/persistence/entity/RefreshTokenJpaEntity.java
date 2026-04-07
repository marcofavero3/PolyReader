package com.polyreader.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity para a tabela {@code refresh_tokens}.
 *
 * <p>O token bruto NUNCA é armazenado — apenas o hash bcrypt.
 * Isso garante que, mesmo em caso de vazamento do banco, os tokens
 * não podem ser usados diretamente.
 *
 * <p><b>Campos:</b>
 * <ul>
 *   <li>{@code tokenHash} — hash bcrypt do refresh token gerado</li>
 *   <li>{@code userId} — dono do token (FK para users)</li>
 *   <li>{@code expiresAt} — momento de expiração</li>
 *   <li>{@code revoked} — true se revogado por logout ou rotação</li>
 * </ul>
 */
@Entity
@Table(name = "refresh_tokens", indexes = {
        @Index(name = "idx_refresh_tokens_user_id", columnList = "user_id"),
        @Index(name = "idx_refresh_tokens_expires_at", columnList = "expires_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Hash bcrypt do refresh token — nunca o token bruto.
     * Único para garantir que não existam duplicatas no banco.
     */
    @Column(name = "token_hash", nullable = false, unique = true, length = 60)
    private String tokenHash;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private boolean revoked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}

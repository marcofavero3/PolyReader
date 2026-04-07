package com.polyreader.domain.entity;

import com.polyreader.domain.valueobject.UserRole;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code User}.
 *
 * <p><b>Por que está no domínio?</b> User é a identidade central do sistema.
 * Toda regra de negócio de autenticação, favoritos e preferências orbita em torno
 * desta entidade. Ela deve existir independentemente de qualquer framework.
 *
 * <p><b>ZERO anotações JPA ou Spring aqui.</b> A persistência é responsabilidade
 * da camada {@code infrastructure/persistence}, que possui sua própria classe
 * {@code UserJpaEntity} mapeada para o banco.
 */
public class User {

    private UUID id;
    private String email;
    private String passwordHash;
    private String displayName;
    private UserRole role;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    // Construtor completo para reconstrução a partir do banco (via mapper)
    public User(UUID id,
                String email,
                String passwordHash,
                String displayName,
                UserRole role,
                boolean active,
                Instant createdAt,
                Instant updatedAt) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Factory method: cria novo usuário — UUID e timestamps gerados aqui,
    // garantindo que a lógica de criação não vaze para a camada de infraestrutura
    public static User create(String email, String passwordHash, String displayName) {
        Instant now = Instant.now();
        return new User(
                UUID.randomUUID(),
                email,
                passwordHash,
                displayName,
                UserRole.USER,
                true,
                now,
                now
        );
    }

    // ── Regras de negócio ────────────────────────────────────────────────────

    /**
     * Realiza soft delete do usuário: preserva dados no banco mas o desativa.
     * Isso é obrigatório para manter integridade referencial com posições,
     * favoritos e histórico.
     */
    public void deactivate() {
        this.active = false;
        this.updatedAt = Instant.now();
    }

    /**
     * Atualiza o nome de exibição do usuário.
     */
    public void updateDisplayName(String newDisplayName) {
        this.displayName = newDisplayName;
        this.updatedAt = Instant.now();
    }

    // ── Getters (sem setters — imutabilidade por convenção) ──────────────────

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getDisplayName() { return displayName; }
    public UserRole getRole() { return role; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

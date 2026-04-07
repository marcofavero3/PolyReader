package com.polyreader.infrastructure.persistence.entity;

import com.polyreader.domain.valueobject.UserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity para a tabela {@code users}.
 *
 * <p><b>Por que existe separada da entidade de domínio?</b>
 * A entidade de domínio {@code User} tem zero dependências de JPA.
 * Esta classe é apenas um "mapeamento técnico" de como o domínio é persistido.
 * O adapter {@code UserRepositoryAdapter} converte entre as duas representações.
 *
 * <p>Sem esta separação, o domínio ficaria poluído com anotações como
 * {@code @Entity}, {@code @Column}, {@code @GeneratedValue}, quebrando
 * a independência de framework que sustenta a Clean Architecture.
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "email", unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Column(name = "active", nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}

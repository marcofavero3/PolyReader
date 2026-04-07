package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.repository.RefreshTokenRepository;
import com.polyreader.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import com.polyreader.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter que implementa o port {@link RefreshTokenRepository} usando JPA.
 *
 * <p>A busca por token é feita pelo hash — a validação bcrypt é feita
 * pelo {@code RefreshTokenService} antes de chamar este adapter.
 */
@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(String tokenHash, String userId, long expiresAt) {
        RefreshTokenJpaEntity entity = RefreshTokenJpaEntity.builder()
                .id(UUID.randomUUID())
                .tokenHash(tokenHash)
                .userId(UUID.fromString(userId))
                .expiresAt(Instant.ofEpochSecond(expiresAt))
                .revoked(false)
                .createdAt(Instant.now())
                .build();
        jpaRepository.save(entity);
    }

    @Override
    public Optional<String> findUserIdByTokenHash(String tokenHash) {
        return jpaRepository
                .findByTokenHashAndRevokedFalseAndExpiresAtAfter(tokenHash, Instant.now())
                .map(e -> e.getUserId().toString());
    }

    @Override
    public void revokeByTokenHash(String tokenHash) {
        jpaRepository.revokeByTokenHash(tokenHash);
    }

    @Override
    public void revokeAllByUserId(String userId) {
        jpaRepository.revokeAllByUserId(UUID.fromString(userId));
    }
}

package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.User;
import com.polyreader.domain.repository.UserRepository;
import com.polyreader.infrastructure.persistence.entity.UserJpaEntity;
import com.polyreader.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter que implementa o port {@link UserRepository} do domínio
 * usando Spring Data JPA.
 *
 * <p><b>Responsabilidade central:</b> Converter entre a entidade de domínio
 * {@link User} e a JPA entity {@link UserJpaEntity}. Essa conversão manual
 * é preferida ao MapStruct aqui porque User não tem setters — cada campo
 * é passado pelo construtor, tornando o mapper gerado desnecessariamente complexo.
 *
 * <p>O domínio chama métodos de {@code UserRepository} (a interface/port);
 * o Spring injeta este adapter como implementação concreta. O domínio
 * nunca conoce que existe Spring Data JPA.
 */
@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = toJpaEntity(user);
        UserJpaEntity saved = jpaRepository.save(entity);
        return toDomainEntity(saved);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomainEntity);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomainEntity);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    // ── Conversões ────────────────────────────────────────────────────────────

    private UserJpaEntity toJpaEntity(User user) {
        return UserJpaEntity.builder()
                .id(user.getId())
                .email(user.getEmail())
                .passwordHash(user.getPasswordHash())
                .displayName(user.getDisplayName())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private User toDomainEntity(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getDisplayName(),
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}

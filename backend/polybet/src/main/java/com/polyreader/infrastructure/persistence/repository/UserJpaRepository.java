package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA Repository para {@link UserJpaEntity}.
 *
 * <p>Esta interface NÃO é o port do domínio — o port é {@code UserRepository}.
 * Esta é apenas a implementação técnica de acesso ao PostgreSQL.
 * O adaptador {@code UserRepositoryAdapter} une os dois mundos.
 */
@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

    Optional<UserJpaEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}

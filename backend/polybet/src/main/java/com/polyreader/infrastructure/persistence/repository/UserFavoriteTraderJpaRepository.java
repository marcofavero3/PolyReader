package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.infrastructure.persistence.entity.UserFavoriteTraderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserFavoriteTraderJpaRepository extends JpaRepository<UserFavoriteTraderJpaEntity, UUID> {

    List<UserFavoriteTraderJpaEntity> findByUserId(UUID userId);

    Optional<UserFavoriteTraderJpaEntity> findByUserIdAndTraderId(UUID userId, UUID traderId);

    boolean existsByUserIdAndTraderId(UUID userId, UUID traderId);
}

package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.infrastructure.persistence.entity.TraderPositionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository para {@link TraderPositionJpaEntity}.
 */
@Repository
public interface TraderPositionJpaRepository extends JpaRepository<TraderPositionJpaEntity, UUID> {

    List<TraderPositionJpaEntity> findByTraderIdAndOpenTrue(UUID traderId);

    List<TraderPositionJpaEntity> findByMarketIdAndOpenTrue(UUID marketId);

    List<TraderPositionJpaEntity> findByTraderId(UUID traderId);
}

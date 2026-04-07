package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.infrastructure.persistence.entity.MarketJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository para {@link MarketJpaEntity}.
 */
@Repository
public interface MarketJpaRepository extends JpaRepository<MarketJpaEntity, UUID> {

    Optional<MarketJpaEntity> findByPolymarketConditionId(String conditionId);

    boolean existsByPolymarketConditionId(String conditionId);

    List<MarketJpaEntity> findByActiveTrue();

    List<MarketJpaEntity> findByActiveTrueAndCategory(MarketCategory category);

    @Query("SELECT m FROM MarketJpaEntity m WHERE m.active = true AND m.resolved = false ORDER BY m.volume24h DESC")
    List<MarketJpaEntity> findTopByVolume24hDesc(Pageable pageable);
}

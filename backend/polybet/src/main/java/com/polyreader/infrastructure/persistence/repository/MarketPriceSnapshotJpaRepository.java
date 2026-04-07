package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.infrastructure.persistence.entity.MarketPriceSnapshotJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository para {@link MarketPriceSnapshotJpaEntity}.
 */
@Repository
public interface MarketPriceSnapshotJpaRepository extends JpaRepository<MarketPriceSnapshotJpaEntity, UUID> {

    /**
     * Busca o snapshot mais próximo de um dado momento para um mercado.
     * Usado para calcular TrendScore: busca o snapshot de ~6h atrás.
     * Usa SQL nativo porque JPQL não suporta ORDER BY com funções de diferença temporal.
     */
    @Query(value = """
            SELECT * FROM market_price_snapshots
            WHERE market_id = :marketId
            ORDER BY ABS(EXTRACT(EPOCH FROM (recorded_at - CAST(:targetTime AS TIMESTAMP WITH TIME ZONE))))
            LIMIT 1
            """, nativeQuery = true)
    Optional<MarketPriceSnapshotJpaEntity> findClosestToTime(
            @Param("marketId") UUID marketId,
            @Param("targetTime") Instant targetTime
    );

    @Query(value = """
            SELECT * FROM market_price_snapshots
            WHERE market_id = :marketId
            ORDER BY recorded_at DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<MarketPriceSnapshotJpaEntity> findRecentByMarketId(
            @Param("marketId") UUID marketId,
            @Param("limit") int limit
    );
}

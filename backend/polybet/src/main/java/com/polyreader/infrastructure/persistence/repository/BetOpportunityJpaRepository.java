package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.domain.valueobject.Side;
import com.polyreader.infrastructure.persistence.entity.BetOpportunityJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface BetOpportunityJpaRepository extends JpaRepository<BetOpportunityJpaEntity, UUID> {

    @Query("""
            SELECT b FROM BetOpportunityJpaEntity b
            JOIN MarketJpaEntity m ON m.id = b.marketId
            WHERE (:side IS NULL OR b.side = :side)
              AND b.overallScore >= :minScore
              AND (:category IS NULL OR m.category = :category)
              AND (:minVolume IS NULL OR m.volume24h >= :minVolume)
            ORDER BY b.overallScore DESC
            """)
    List<BetOpportunityJpaEntity> findBestOpportunities(
            @Param("side") Side side,
            @Param("minScore") BigDecimal minScore,
            @Param("category") String category,
            @Param("minVolume") BigDecimal minVolume,
            Pageable pageable
    );

    @Modifying
    @Query("""
            DELETE FROM BetOpportunityJpaEntity b
            WHERE b.id NOT IN (
                SELECT b2.id FROM BetOpportunityJpaEntity b2
                ORDER BY b2.generatedAt DESC
                LIMIT :keepCount
            )
            """)
    int deleteOldKeepingLatest(@Param("keepCount") int keepCount);
}

package com.polyreader.infrastructure.persistence.entity;

import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.ResolutionValue;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity para a tabela {@code markets}.
 */
@Entity
@Table(name = "markets", indexes = {
        @Index(name = "idx_markets_condition_id", columnList = "polymarket_condition_id"),
        @Index(name = "idx_markets_category_active", columnList = "category, active"),
        @Index(name = "idx_markets_volume24h", columnList = "volume_24h DESC")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "polymarket_condition_id", unique = true, nullable = false, length = 100)
    private String polymarketConditionId;

    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private MarketCategory category;

    @Column(name = "current_price_yes", nullable = false, precision = 10, scale = 6)
    private BigDecimal currentPriceYes;

    @Column(name = "current_price_no", nullable = false, precision = 10, scale = 6)
    private BigDecimal currentPriceNo;

    @Column(name = "volume_24h", nullable = false, precision = 20, scale = 2)
    private BigDecimal volume24h;

    @Column(name = "total_liquidity", nullable = false, precision = 20, scale = 2)
    private BigDecimal totalLiquidity;

    @Column(name = "spread", nullable = false, precision = 10, scale = 6)
    private BigDecimal spread;

    @Column(name = "end_date")
    private Instant endDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "resolved", nullable = false)
    private boolean resolved;

    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_value", length = 5)
    private ResolutionValue resolutionValue;

    @Column(name = "last_synced_at", nullable = false)
    private Instant lastSyncedAt;
}

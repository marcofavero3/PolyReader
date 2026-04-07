package com.polyreader.infrastructure.persistence.entity;

import com.polyreader.domain.valueobject.Side;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bet_opportunities")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BetOpportunityJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "market_id", nullable = false)
    private UUID marketId;

    @Enumerated(EnumType.STRING)
    @Column(name = "side", nullable = false, length = 5)
    private Side side;

    @Column(name = "overall_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "volume_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal volumeScore;

    @Column(name = "liquidity_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal liquidityScore;

    @Column(name = "spread_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal spreadScore;

    @Column(name = "trader_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal traderScore;

    @Column(name = "trend_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal trendScore;

    @Column(name = "smart_money_ratio", nullable = false, precision = 5, scale = 4)
    private BigDecimal smartMoneyRatio;

    @Column(name = "reasoning", columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;
}

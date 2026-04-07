package com.polyreader.infrastructure.persistence.entity;

import com.polyreader.domain.valueobject.ConfidenceLevel;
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
@Table(name = "trader_positions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TraderPositionJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "trader_id", nullable = false)
    private UUID traderId;

    @Column(name = "market_id", nullable = false)
    private UUID marketId;

    @Enumerated(EnumType.STRING)
    @Column(name = "side", nullable = false, length = 5)
    private Side side;

    @Column(name = "entry_price", nullable = false, precision = 10, scale = 6)
    private BigDecimal entryPrice;

    @Column(name = "current_price", nullable = false, precision = 10, scale = 6)
    private BigDecimal currentPrice;

    @Column(name = "invested_amount", nullable = false, precision = 20, scale = 2)
    private BigDecimal investedAmount;

    @Column(name = "current_profit", nullable = false, precision = 20, scale = 2)
    private BigDecimal currentProfit;

    @Column(name = "current_roi", nullable = false, precision = 10, scale = 6)
    private BigDecimal currentRoi;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence_level", nullable = false, length = 10)
    private ConfidenceLevel confidenceLevel;

    @Column(name = "open", nullable = false)
    private boolean open;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}

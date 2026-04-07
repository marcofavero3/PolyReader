package com.polyreader.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "market_price_snapshots")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketPriceSnapshotJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "market_id", nullable = false)
    private UUID marketId;

    @Column(name = "price_yes", nullable = false, precision = 10, scale = 6)
    private BigDecimal priceYes;

    @Column(name = "price_no", nullable = false, precision = 10, scale = 6)
    private BigDecimal priceNo;

    @Column(name = "volume", nullable = false, precision = 20, scale = 2)
    private BigDecimal volume;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
}

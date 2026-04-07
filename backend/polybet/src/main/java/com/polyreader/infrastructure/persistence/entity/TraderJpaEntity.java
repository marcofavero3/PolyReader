package com.polyreader.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity para a tabela {@code traders}.
 */
@Entity
@Table(name = "traders", indexes = {
        @Index(name = "idx_traders_wallet_address", columnList = "wallet_address"),
        @Index(name = "idx_traders_roi_desc", columnList = "real_roi DESC")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TraderJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "wallet_address", unique = true, nullable = false, length = 42)
    private String walletAddress;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(name = "total_profit", nullable = false, precision = 20, scale = 2)
    private BigDecimal totalProfit;

    @Column(name = "real_roi", nullable = false, precision = 10, scale = 6)
    private BigDecimal realRoi;

    @Column(name = "total_volume", nullable = false, precision = 20, scale = 2)
    private BigDecimal totalVolume;

    @Column(name = "total_trades", nullable = false)
    private int totalTrades;

    @Column(name = "last_synced_at", nullable = false)
    private Instant lastSyncedAt;

    @Column(name = "active", nullable = false)
    private boolean active;
}

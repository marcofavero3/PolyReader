package com.polyreader.domain.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code Trader}.
 *
 * <p>Representa um trader do Polymarket que é monitorado pelo sistema.
 * O {@code walletAddress} é o identificador on-chain imutável — é por ele que
 * todas as buscas na API do Polymarket são realizadas.
 *
 * <p>Os campos de performance (totalProfit, realRoi, etc.) são calculados
 * e atualizados pelo job {@code syncLeaderboard} a cada 30 minutos.
 */
public class Trader {

    private UUID id;
    private String walletAddress;
    private String displayName;
    private BigDecimal totalProfit;

    /**
     * ROI calculado com custo real de entrada.
     * Diferente do ROI simples, considera slippage e fees pagos.
     */
    private BigDecimal realRoi;

    private BigDecimal totalVolume;
    private int totalTrades;
    private Instant lastSyncedAt;
    private boolean active;

    public Trader(UUID id,
                  String walletAddress,
                  String displayName,
                  BigDecimal totalProfit,
                  BigDecimal realRoi,
                  BigDecimal totalVolume,
                  int totalTrades,
                  Instant lastSyncedAt,
                  boolean active) {
        this.id = id;
        this.walletAddress = walletAddress;
        this.displayName = displayName;
        this.totalProfit = totalProfit;
        this.realRoi = realRoi;
        this.totalVolume = totalVolume;
        this.totalTrades = totalTrades;
        this.lastSyncedAt = lastSyncedAt;
        this.active = active;
    }

    /**
     * Factory method para criação de novo trader descoberto no leaderboard.
     */
    public static Trader create(String walletAddress,
                                String displayName,
                                BigDecimal totalProfit,
                                BigDecimal realRoi,
                                BigDecimal totalVolume,
                                int totalTrades) {
        return new Trader(
                UUID.randomUUID(),
                walletAddress,
                displayName,
                totalProfit,
                realRoi,
                totalVolume,
                totalTrades,
                Instant.now(),
                true
        );
    }

    /**
     * Atualiza as métricas de performance com dados frescos do leaderboard.
     * Chamado pelo job de sincronização — idempotente por design.
     */
    public void updateMetrics(String displayName,
                               BigDecimal totalProfit,
                               BigDecimal realRoi,
                               BigDecimal totalVolume,
                               int totalTrades) {
        this.displayName = displayName;
        this.totalProfit = totalProfit;
        this.realRoi = realRoi;
        this.totalVolume = totalVolume;
        this.totalTrades = totalTrades;
        this.lastSyncedAt = Instant.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public String getWalletAddress() { return walletAddress; }
    public String getDisplayName() { return displayName; }
    public BigDecimal getTotalProfit() { return totalProfit; }
    public BigDecimal getRealRoi() { return realRoi; }
    public BigDecimal getTotalVolume() { return totalVolume; }
    public int getTotalTrades() { return totalTrades; }
    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public boolean isActive() { return active; }
}

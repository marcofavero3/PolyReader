package com.polyreader.domain.entity;

import com.polyreader.domain.valueobject.ConfidenceLevel;
import com.polyreader.domain.valueobject.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code TraderPosition}.
 *
 * <p>Representa uma posição aberta ou fechada de um {@link Trader} em um {@link Market}.
 * É aqui que acontece o cálculo de {@code confidenceLevel}, que reflete
 * o quanto o trader acredita na posição comparado ao seu comportamento histórico.
 *
 * <p><b>ConfidenceLevel:</b>
 * <ul>
 *   <li>HIGH: investido &gt; 2x média do trader → forte convicção</li>
 *   <li>MEDIUM: 0.8x a 2x a média → comportamento normal</li>
 *   <li>LOW: &lt; 0.8x a média → entrada cautelosa</li>
 * </ul>
 */
public class TraderPosition {

    private UUID id;
    private Trader trader;
    private Market market;
    private Side side;
    private BigDecimal entryPrice;
    private BigDecimal currentPrice;
    private BigDecimal investedAmount;
    private BigDecimal currentProfit;
    private BigDecimal currentRoi;
    private ConfidenceLevel confidenceLevel;
    private boolean open;
    private Instant createdAt;
    private Instant updatedAt;

    public TraderPosition(UUID id,
                          Trader trader,
                          Market market,
                          Side side,
                          BigDecimal entryPrice,
                          BigDecimal currentPrice,
                          BigDecimal investedAmount,
                          BigDecimal currentProfit,
                          BigDecimal currentRoi,
                          ConfidenceLevel confidenceLevel,
                          boolean open,
                          Instant createdAt,
                          Instant updatedAt) {
        this.id = id;
        this.trader = trader;
        this.market = market;
        this.side = side;
        this.entryPrice = entryPrice;
        this.currentPrice = currentPrice;
        this.investedAmount = investedAmount;
        this.currentProfit = currentProfit;
        this.currentRoi = currentRoi;
        this.confidenceLevel = confidenceLevel;
        this.open = open;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method que calcula o {@link ConfidenceLevel} automaticamente.
     *
     * @param traderAvgInvestment média histórica de investimento do trader (vinda do domínio)
     */
    public static TraderPosition create(Trader trader,
                                        Market market,
                                        Side side,
                                        BigDecimal entryPrice,
                                        BigDecimal currentPrice,
                                        BigDecimal investedAmount,
                                        BigDecimal currentProfit,
                                        BigDecimal currentRoi,
                                        BigDecimal traderAvgInvestment) {
        Instant now = Instant.now();
        ConfidenceLevel confidence = calculateConfidence(investedAmount, traderAvgInvestment);
        return new TraderPosition(
                UUID.randomUUID(),
                trader,
                market,
                side,
                entryPrice,
                currentPrice,
                investedAmount,
                currentProfit,
                currentRoi,
                confidence,
                true,
                now,
                now
        );
    }

    /**
     * Regra de negócio central: calcula o nível de convicção do trader com base
     * na proporção entre o valor investido e sua média histórica.
     */
    private static ConfidenceLevel calculateConfidence(BigDecimal invested,
                                                        BigDecimal avgInvestment) {
        if (avgInvestment == null || avgInvestment.compareTo(BigDecimal.ZERO) == 0) {
            return ConfidenceLevel.MEDIUM;
        }
        double ratio = invested.doubleValue() / avgInvestment.doubleValue();
        if (ratio > 2.0) return ConfidenceLevel.HIGH;
        if (ratio >= 0.8) return ConfidenceLevel.MEDIUM;
        return ConfidenceLevel.LOW;
    }

    /**
     * Atualiza os dados de preço e P&L da posição.
     */
    public void updatePriceAndPnl(BigDecimal currentPrice,
                                   BigDecimal currentProfit,
                                   BigDecimal currentRoi) {
        this.currentPrice = currentPrice;
        this.currentProfit = currentProfit;
        this.currentRoi = currentRoi;
        this.updatedAt = Instant.now();
    }

    /**
     * Fecha a posição quando o trader sai do mercado.
     */
    public void close() {
        this.open = false;
        this.updatedAt = Instant.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public Trader getTrader() { return trader; }
    public Market getMarket() { return market; }
    public Side getSide() { return side; }
    public BigDecimal getEntryPrice() { return entryPrice; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public BigDecimal getInvestedAmount() { return investedAmount; }
    public BigDecimal getCurrentProfit() { return currentProfit; }
    public BigDecimal getCurrentRoi() { return currentRoi; }
    public ConfidenceLevel getConfidenceLevel() { return confidenceLevel; }
    public boolean isOpen() { return open; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

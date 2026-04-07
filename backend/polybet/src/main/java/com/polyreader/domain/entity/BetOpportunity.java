package com.polyreader.domain.entity;

import com.polyreader.domain.valueobject.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code BetOpportunity}.
 *
 * <p>Produto final do motor de análise ({@code BetScoringService}).
 * Agrega todos os scores individuais em um {@code overallScore} de 0 a 100
 * e fornece um {@code reasoning} textual explicando por que aquela aposta
 * foi considerada uma boa oportunidade.
 *
 * <p>As oportunidades são recalculadas a cada 20 minutos pelo scheduler.
 * O banco mantém apenas as 500 mais recentes para evitar crescimento descontrolado.
 */
public class BetOpportunity {

    private UUID id;
    private Market market;
    private Side side;

    /** Score geral ponderado — 0 a 100 */
    private BigDecimal overallScore;

    /** Scores individuais por critério */
    private BigDecimal volumeScore;
    private BigDecimal liquidityScore;
    private BigDecimal spreadScore;
    private BigDecimal traderScore;
    private BigDecimal trendScore;

    /**
     * Proporção de top traders posicionados no mesmo lado (0.0 a 1.0).
     * Ex: 0.73 = 73% dos top traders monitorados estão nesse lado.
     */
    private BigDecimal smartMoneyRatio;

    /** Explicação gerada pelo motor de análise para o usuário */
    private String reasoning;

    private Instant generatedAt;

    public BetOpportunity(UUID id,
                          Market market,
                          Side side,
                          BigDecimal overallScore,
                          BigDecimal volumeScore,
                          BigDecimal liquidityScore,
                          BigDecimal spreadScore,
                          BigDecimal traderScore,
                          BigDecimal trendScore,
                          BigDecimal smartMoneyRatio,
                          String reasoning,
                          Instant generatedAt) {
        this.id = id;
        this.market = market;
        this.side = side;
        this.overallScore = overallScore;
        this.volumeScore = volumeScore;
        this.liquidityScore = liquidityScore;
        this.spreadScore = spreadScore;
        this.traderScore = traderScore;
        this.trendScore = trendScore;
        this.smartMoneyRatio = smartMoneyRatio;
        this.reasoning = reasoning;
        this.generatedAt = generatedAt;
    }

    public static BetOpportunity create(Market market,
                                        Side side,
                                        BigDecimal overallScore,
                                        BigDecimal volumeScore,
                                        BigDecimal liquidityScore,
                                        BigDecimal spreadScore,
                                        BigDecimal traderScore,
                                        BigDecimal trendScore,
                                        BigDecimal smartMoneyRatio,
                                        String reasoning) {
        return new BetOpportunity(
                UUID.randomUUID(),
                market,
                side,
                overallScore,
                volumeScore,
                liquidityScore,
                spreadScore,
                traderScore,
                trendScore,
                smartMoneyRatio,
                reasoning,
                Instant.now()
        );
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public Market getMarket() { return market; }
    public Side getSide() { return side; }
    public BigDecimal getOverallScore() { return overallScore; }
    public BigDecimal getVolumeScore() { return volumeScore; }
    public BigDecimal getLiquidityScore() { return liquidityScore; }
    public BigDecimal getSpreadScore() { return spreadScore; }
    public BigDecimal getTraderScore() { return traderScore; }
    public BigDecimal getTrendScore() { return trendScore; }
    public BigDecimal getSmartMoneyRatio() { return smartMoneyRatio; }
    public String getReasoning() { return reasoning; }
    public Instant getGeneratedAt() { return generatedAt; }
}

package com.polyreader.domain.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code MarketPriceSnapshot}.
 *
 * <p>Registra o estado de preço de um mercado num momento no tempo.
 * Coletado a cada hora pelo scheduler para alimentar o cálculo de
 * {@code TrendScore} no motor de análise.
 *
 * <p>O TrendScore compara o {@code currentPriceYes} atual com o snapshot
 * de 6h atrás. Para isso, a query busca o snapshot mais próximo de
 * {@code now() - 6h}.
 */
public class MarketPriceSnapshot {

    private UUID id;
    private Market market;
    private BigDecimal priceYes;
    private BigDecimal priceNo;
    private BigDecimal volume;
    private Instant recordedAt;

    public MarketPriceSnapshot(UUID id,
                               Market market,
                               BigDecimal priceYes,
                               BigDecimal priceNo,
                               BigDecimal volume,
                               Instant recordedAt) {
        this.id = id;
        this.market = market;
        this.priceYes = priceYes;
        this.priceNo = priceNo;
        this.volume = volume;
        this.recordedAt = recordedAt;
    }

    public static MarketPriceSnapshot create(Market market,
                                             BigDecimal priceYes,
                                             BigDecimal priceNo,
                                             BigDecimal volume) {
        return new MarketPriceSnapshot(
                UUID.randomUUID(),
                market,
                priceYes,
                priceNo,
                volume,
                Instant.now()
        );
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public Market getMarket() { return market; }
    public BigDecimal getPriceYes() { return priceYes; }
    public BigDecimal getPriceNo() { return priceNo; }
    public BigDecimal getVolume() { return volume; }
    public Instant getRecordedAt() { return recordedAt; }
}

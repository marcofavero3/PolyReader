package com.polyreader.domain.entity;

import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.ResolutionValue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code Market}.
 *
 * <p>Representa um mercado de predição do Polymarket. O {@code polymarketConditionId}
 * é a chave primária da API externa — é por ele que buscamos preços, spreads e
 * histórico no CLOB e Gamma API.
 *
 * <p>Os preços {@code currentPriceYes} e {@code currentPriceNo} são probabilidades
 * implícitas (0.0 a 1.0). Ex: preço YES = 0.73 significa 73% de chance de YES.
 */
public class Market {

    private UUID id;

    /**
     * Identificador único na API do Polymarket (condition_id).
     * Usado para buscar dados nos 3 endpoints externos.
     */
    private String polymarketConditionId;

    private String question;
    private MarketCategory category;

    /** Probabilidade implícita do YES (0.0 a 1.0) */
    private BigDecimal currentPriceYes;

    /** Probabilidade implícita do NO (0.0 a 1.0) */
    private BigDecimal currentPriceNo;

    private BigDecimal volume24h;
    private BigDecimal totalLiquidity;

    /** Diferença entre melhor bid e melhor ask no CLOB */
    private BigDecimal spread;

    private Instant endDate;
    private boolean active;
    private boolean resolved;

    /** null enquanto não resolvido */
    private ResolutionValue resolutionValue;

    private Instant lastSyncedAt;

    public Market(UUID id,
                  String polymarketConditionId,
                  String question,
                  MarketCategory category,
                  BigDecimal currentPriceYes,
                  BigDecimal currentPriceNo,
                  BigDecimal volume24h,
                  BigDecimal totalLiquidity,
                  BigDecimal spread,
                  Instant endDate,
                  boolean active,
                  boolean resolved,
                  ResolutionValue resolutionValue,
                  Instant lastSyncedAt) {
        this.id = id;
        this.polymarketConditionId = polymarketConditionId;
        this.question = question;
        this.category = category;
        this.currentPriceYes = currentPriceYes;
        this.currentPriceNo = currentPriceNo;
        this.volume24h = volume24h;
        this.totalLiquidity = totalLiquidity;
        this.spread = spread;
        this.endDate = endDate;
        this.active = active;
        this.resolved = resolved;
        this.resolutionValue = resolutionValue;
        this.lastSyncedAt = lastSyncedAt;
    }

    /**
     * Factory method para criação de um novo mercado a partir de dados da API.
     */
    public static Market create(String polymarketConditionId,
                                String question,
                                MarketCategory category,
                                BigDecimal currentPriceYes,
                                BigDecimal currentPriceNo,
                                BigDecimal volume24h,
                                BigDecimal totalLiquidity,
                                BigDecimal spread,
                                Instant endDate) {
        return new Market(
                UUID.randomUUID(),
                polymarketConditionId,
                question,
                category,
                currentPriceYes,
                currentPriceNo,
                volume24h,
                totalLiquidity,
                spread,
                endDate,
                true,
                false,
                null,
                Instant.now()
        );
    }

    /**
     * Atualiza os dados de mercado (preços, liquidez, spread).
     * Idempotente — seguro para rodar múltiplas vezes com os mesmos dados.
     */
    public void updateMarketData(BigDecimal currentPriceYes,
                                  BigDecimal currentPriceNo,
                                  BigDecimal volume24h,
                                  BigDecimal totalLiquidity,
                                  BigDecimal spread) {
        this.currentPriceYes = currentPriceYes;
        this.currentPriceNo = currentPriceNo;
        this.volume24h = volume24h;
        this.totalLiquidity = totalLiquidity;
        this.spread = spread;
        this.lastSyncedAt = Instant.now();
    }

    /**
     * Resolve o mercado com o resultado final.
     */
    public void resolve(ResolutionValue result) {
        this.resolved = true;
        this.active = false;
        this.resolutionValue = result;
        this.lastSyncedAt = Instant.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public String getPolymarketConditionId() { return polymarketConditionId; }
    public String getQuestion() { return question; }
    public MarketCategory getCategory() { return category; }
    public BigDecimal getCurrentPriceYes() { return currentPriceYes; }
    public BigDecimal getCurrentPriceNo() { return currentPriceNo; }
    public BigDecimal getVolume24h() { return volume24h; }
    public BigDecimal getTotalLiquidity() { return totalLiquidity; }
    public BigDecimal getSpread() { return spread; }
    public Instant getEndDate() { return endDate; }
    public boolean isActive() { return active; }
    public boolean isResolved() { return resolved; }
    public ResolutionValue getResolutionValue() { return resolutionValue; }
    public Instant getLastSyncedAt() { return lastSyncedAt; }
}

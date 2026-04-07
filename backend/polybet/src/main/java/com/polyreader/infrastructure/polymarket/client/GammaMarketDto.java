package com.polyreader.infrastructure.polymarket.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO de resposta da Gamma API para um mercado.
 *
 * <p>{@code @JsonIgnoreProperties(ignoreUnknown = true)} garante que campos
 * novos adicionados pela Polymarket não quebrem a deserialização.
 *
 * <p><b>Mapeamento de campos da API → domínio:</b>
 * <ul>
 *   <li>{@code conditionId} → {@code Market.polymarketConditionId}</li>
 *   <li>{@code question} → {@code Market.question}</li>
 *   <li>{@code outcomePrices} → array com [priceYes, priceNo]</li>
 *   <li>{@code volume24hr} → {@code Market.volume24h}</li>
 *   <li>{@code liquidityNum} → {@code Market.totalLiquidity}</li>
 * </ul>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GammaMarketDto(

        @JsonProperty("conditionId")
        String conditionId,

        @JsonProperty("question")
        String question,

        /**
         * Array de strings com os preços dos outcomes: ["0.73", "0.27"]
         * O índice 0 é YES, o índice 1 é NO.
         */
        @JsonProperty("outcomePrices")
        List<String> outcomePrices,

        @JsonProperty("volume24hr")
        BigDecimal volume24hr,

        @JsonProperty("liquidityNum")
        BigDecimal liquidityNum,

        @JsonProperty("spread")
        BigDecimal spread,

        @JsonProperty("endDateIso")
        String endDateIso,

        @JsonProperty("active")
        Boolean active,

        @JsonProperty("closed")
        Boolean closed,

        @JsonProperty("resolved")
        Boolean resolved,

        /**
         * Tags da API — usadas para mapear para {@code MarketCategory}.
         * Ex: ["politics"], ["crypto", "defi"]
         */
        @JsonProperty("tags")
        List<TagDto> tags,

        /**
         * Tokens do mercado — cada mercado tem 2 tokens (YES e NO).
         * O tokenId é necessário para buscar preço e spread no CLOB.
         */
        @JsonProperty("tokens")
        List<TokenDto> tokens
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TagDto(
            @JsonProperty("id") String id,
            @JsonProperty("label") String label,
            @JsonProperty("slug") String slug
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TokenDto(
            @JsonProperty("token_id") String tokenId,
            @JsonProperty("outcome") String outcome,  // "Yes" ou "No"
            @JsonProperty("price") BigDecimal price
    ) {}
}

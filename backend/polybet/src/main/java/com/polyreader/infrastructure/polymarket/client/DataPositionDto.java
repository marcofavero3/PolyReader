package com.polyreader.infrastructure.polymarket.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * DTO de posição de um trader da Data API.
 *
 * <p>Representa uma posição aberta ou fechada de um trader em um mercado.
 * Retornada pelos endpoints {@code /positions} e {@code /trades}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DataPositionDto(

        @JsonProperty("conditionId")
        String conditionId,

        @JsonProperty("market")
        String marketTitle,

        /**
         * Lado da posição: "YES" ou "NO".
         */
        @JsonProperty("outcome")
        String outcome,

        /**
         * Preço médio de entrada (0.0 a 1.0).
         */
        @JsonProperty("avgPrice")
        BigDecimal avgPrice,

        /**
         * Preço atual do lado da posição (0.0 a 1.0).
         */
        @JsonProperty("curPrice")
        BigDecimal curPrice,

        /**
         * Valor total investido em USD.
         */
        @JsonProperty("size")
        BigDecimal size,

        /**
         * Lucro/prejuízo não realizado em USD.
         */
        @JsonProperty("pnl")
        BigDecimal pnl,

        /**
         * ROI da posição.
         */
        @JsonProperty("roi")
        BigDecimal roi,

        /**
         * Se a posição ainda está aberta.
         */
        @JsonProperty("isOpen")
        Boolean isOpen
) {}

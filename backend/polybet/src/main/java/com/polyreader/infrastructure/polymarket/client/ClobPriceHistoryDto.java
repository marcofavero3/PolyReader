package com.polyreader.infrastructure.polymarket.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO de histórico de preços da CLOB API.
 *
 * <p>Cada entrada de histórico contém um timestamp Unix e o preço naquele momento.
 * Usado para calcular o {@code TrendScore}: compara preço atual vs preço de 6h atrás.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClobPriceHistoryDto(

        @JsonProperty("history")
        List<PricePoint> history
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PricePoint(
            /**
             * Timestamp Unix em segundos.
             */
            @JsonProperty("t")
            Long timestamp,

            /**
             * Preço no momento (0.0 a 1.0).
             */
            @JsonProperty("p")
            BigDecimal price
    ) {}
}

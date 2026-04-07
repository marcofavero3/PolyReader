package com.polyreader.infrastructure.polymarket.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * DTO de spread da CLOB API.
 *
 * <p>O spread é a diferença entre o melhor preço de venda (ask) e
 * o melhor preço de compra (bid) no order book.
 * Um spread pequeno indica alta liquidez e menor custo de entrada/saída.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClobSpreadDto(

        @JsonProperty("spread")
        BigDecimal spread,

        @JsonProperty("ask")
        BigDecimal ask,

        @JsonProperty("bid")
        BigDecimal bid
) {}

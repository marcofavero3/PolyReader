package com.polyreader.infrastructure.polymarket.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * DTO de preço da CLOB API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClobPriceDto(

        @JsonProperty("price")
        BigDecimal price
) {}

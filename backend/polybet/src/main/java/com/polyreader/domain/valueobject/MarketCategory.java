package com.polyreader.domain.valueobject;

/**
 * Categoria de um mercado do Polymarket.
 *
 * <p>Usado para filtrar e agrupar mercados por área temática.
 * O mapeamento de tags da API Gamma para esta enum é feito
 * no {@code infrastructure/polymarket/mapper}.
 */
public enum MarketCategory {
    POLITICS,
    SPORTS,
    CRYPTO,
    ECONOMY,
    CULTURE,
    TECH,
    FINANCE,
    CLIMATE,
    OTHER
}

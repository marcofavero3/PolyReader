package com.polyreader.application.dto.response;

import com.polyreader.domain.valueobject.MarketCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response de mercado — campos alinhados com o frontend Angular (api.dto.ts: MarketDTO).
 *
 * Campos exatos esperados pelo frontend:
 * polymarketConditionId, question, category, currentPriceYes, currentPriceNo,
 * volume24h, totalLiquidity, spread, endDate, active, resolved
 */
public record MarketResponse(
        UUID id,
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
        boolean resolved
) {}

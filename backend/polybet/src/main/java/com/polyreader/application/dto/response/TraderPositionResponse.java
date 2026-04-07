package com.polyreader.application.dto.response;

import com.polyreader.domain.valueobject.ConfidenceLevel;
import com.polyreader.domain.valueobject.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response de posição de trader — alinhado com api.dto.ts: TraderPositionDTO.
 * O market é embutido no response conforme esperado pelo frontend.
 */
public record TraderPositionResponse(
        UUID id,
        Side side,
        BigDecimal entryPrice,
        BigDecimal currentPrice,
        BigDecimal investedAmount,
        BigDecimal currentProfit,
        BigDecimal currentRoi,
        ConfidenceLevel confidenceLevel,
        boolean open,
        Instant createdAt,
        MarketResponse market
) {}

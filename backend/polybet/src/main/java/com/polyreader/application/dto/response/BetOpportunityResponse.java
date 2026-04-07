package com.polyreader.application.dto.response;

import com.polyreader.domain.valueobject.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response de oportunidade de aposta — alinhado com api.dto.ts: BetOpportunityDTO.
 *
 * Campos exatos esperados pelo frontend:
 * - id, side, overallScore, smartMoneyRatio, reasoning, generatedAt
 * - scoreBreakdown: { volumeScore, liquidityScore, spreadScore, traderScore, trendScore }
 * - market: MarketResponse (embutido)
 * - topTraders: List<TraderResponse> (embutido)
 */
public record BetOpportunityResponse(
        UUID id,
        Side side,
        BigDecimal overallScore,
        BigDecimal smartMoneyRatio,
        String reasoning,
        Instant generatedAt,
        ScoreBreakdown scoreBreakdown,
        MarketResponse market,
        List<TraderResponse> topTraders
) {
    public record ScoreBreakdown(
            BigDecimal volumeScore,
            BigDecimal liquidityScore,
            BigDecimal spreadScore,
            BigDecimal traderScore,
            BigDecimal trendScore
    ) {}
}

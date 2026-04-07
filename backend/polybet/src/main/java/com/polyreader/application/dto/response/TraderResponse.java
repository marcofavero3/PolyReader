package com.polyreader.application.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Response resumido de um trader para listagens. */
public record TraderResponse(
        UUID id,
        String walletAddress,
        String displayName,
        BigDecimal totalProfit,
        BigDecimal realRoi,
        BigDecimal totalVolume,
        int totalTrades,
        Instant lastSyncedAt
) {}

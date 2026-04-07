package com.polyreader.application.dto.response;

import java.util.List;

/**
 * Response de trader com posições embutidas.
 *
 * Usado em dois contextos:
 * - GET /favorites → retorna Array<TraderWithPositionsResponse>
 * - GET /traders/{wallet}/positions → retorna um único objeto
 *
 * Alinhado com api.dto.ts: { trader: TraderDTO; positions: TraderPositionDTO[] }
 */
public record TraderWithPositionsResponse(
        TraderResponse trader,
        List<TraderPositionResponse> positions
) {}

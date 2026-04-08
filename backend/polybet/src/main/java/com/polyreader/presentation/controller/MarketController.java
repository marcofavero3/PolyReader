package com.polyreader.presentation.controller;

import com.polyreader.application.dto.response.MarketResponse;
import com.polyreader.application.dto.response.PageResponse;
import com.polyreader.application.usecase.GetMarketsUseCase;
import com.polyreader.domain.valueobject.MarketCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/markets")
@Tag(name = "Mercados", description = "Consulta de mercados de predição do Polymarket")
@SecurityRequirement(name = "bearerAuth")
public class MarketController {

    private final GetMarketsUseCase getMarketsUseCase;

    public MarketController(GetMarketsUseCase getMarketsUseCase) {
        this.getMarketsUseCase = getMarketsUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar mercados ativos",
               description = "Retorna mercados ativos, opcionalmente filtrados por categoria")
    public PageResponse<MarketResponse> listActive(
            @Parameter(description = "Categoria: POLITICS, SPORTS, CRYPTO, ECONOMY, TECH, FINANCE, CLIMATE, CULTURE, OTHER")
            @RequestParam(required = false) MarketCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return getMarketsUseCase.listActive(category, page, Math.min(size, 100));
    }

    @GetMapping("/top")
    @Operation(summary = "Top mercados por volume",
               description = "Retorna os mercados com maior volume de negociação em 24h")
    public List<MarketResponse> getTopByVolume(
            @Parameter(description = "Número de mercados retornados (padrão 20, máx 100)")
            @RequestParam(defaultValue = "20") int limit) {
        return getMarketsUseCase.getTopByVolume(Math.min(limit, 100));
    }

    @GetMapping("/{conditionId}")
    @Operation(summary = "Detalhe do mercado",
               description = "Retorna dados completos de um mercado pelo conditionId")
    public MarketResponse getMarket(@PathVariable String conditionId) {
        return getMarketsUseCase.getByConditionId(conditionId);
    }
}

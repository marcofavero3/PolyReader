package com.polyreader.presentation.controller;

import com.polyreader.application.dto.response.BetOpportunityResponse;
import com.polyreader.application.dto.response.PageResponse;
import com.polyreader.application.usecase.GetOpportunitiesUseCase;
import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.Side;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/opportunities")
@Tag(name = "Oportunidades", description = "Ranking de oportunidades de aposta analisadas pelo motor de scoring")
@SecurityRequirement(name = "bearerAuth")
public class OpportunitiesController {

    private final GetOpportunitiesUseCase getOpportunitiesUseCase;

    public OpportunitiesController(GetOpportunitiesUseCase getOpportunitiesUseCase) {
        this.getOpportunitiesUseCase = getOpportunitiesUseCase;
    }

    @GetMapping("/best")
    @Operation(
        summary = "Melhores oportunidades",
        description = """
            Retorna as oportunidades de aposta com maior score calculado pelo motor de análise.
            O score combina 5 critérios ponderados:
            - Volume 24h (25%): mercados com alto volume têm mais liquidez e menor slippage
            - Liquidez total (20%): proteção contra manipulação de preço
            - Spread bid-ask (20%): spread estreito reduz custo de entrada/saída
            - Smart Money (25%): proporção dos top traders posicionados nesse lado
            - Tendência de preço (10%): variação de preço nas últimas 6h
            """
    )
    public PageResponse<BetOpportunityResponse> getBestOpportunities(
            @Parameter(description = "Filtrar por categoria de mercado")
            @RequestParam(required = false) MarketCategory category,

            @Parameter(description = "Score mínimo (0-100, padrão 40)")
            @RequestParam(required = false) BigDecimal minScore,

            @Parameter(description = "Filtrar por lado: YES ou NO")
            @RequestParam(required = false) Side side,

            @Parameter(description = "Volume mínimo 24h em USD")
            @RequestParam(required = false) BigDecimal minVolume,

            @Parameter(description = "Página (começa em 0)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Itens por página (máx 50)")
            @RequestParam(defaultValue = "20") int size) {

        return getOpportunitiesUseCase.getBest(category, minScore, side, minVolume, page, size);
    }
}

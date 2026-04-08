package com.polyreader.presentation.controller;

import com.polyreader.application.dto.response.TraderPositionResponse;
import com.polyreader.application.dto.response.TraderResponse;
import com.polyreader.application.dto.response.TraderWithPositionsResponse;
import com.polyreader.application.usecase.GetTradersUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/traders")
@Tag(name = "Traders", description = "Consulta de traders monitorados e suas posições")
@SecurityRequirement(name = "bearerAuth")
public class TraderController {

    private final GetTradersUseCase getTradersUseCase;

    public TraderController(GetTradersUseCase getTradersUseCase) {
        this.getTradersUseCase = getTradersUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar top traders",
               description = "Retorna os traders com maior ROI monitorados pelo sistema")
    public List<TraderResponse> listTopTraders(
            @Parameter(description = "Máximo de traders retornados (padrão 50, máx 100)")
            @RequestParam(defaultValue = "50") int limit) {
        return getTradersUseCase.listTopTraders(Math.min(limit, 100));
    }

    @GetMapping("/{walletAddress}")
    @Operation(summary = "Detalhe do trader",
               description = "Retorna dados de um trader pelo endereço Ethereum")
    public TraderResponse getTrader(
            @Parameter(description = "Endereço Ethereum do trader (0x...)")
            @PathVariable String walletAddress) {
        return getTradersUseCase.getByWallet(walletAddress);
    }

    @GetMapping("/{walletAddress}/positions")
    @Operation(summary = "Posições abertas",
               description = "Lista as posições abertas de um trader em mercados ativos")
    public TraderWithPositionsResponse getOpenPositions(
            @PathVariable String walletAddress) {
        return getTradersUseCase.getWithPositions(walletAddress);
    }
}

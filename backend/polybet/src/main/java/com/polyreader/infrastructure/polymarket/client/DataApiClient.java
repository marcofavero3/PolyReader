package com.polyreader.infrastructure.polymarket.client;

import com.polyreader.domain.exception.PolymarketApiException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * Client para a Data API do Polymarket.
 *
 * <p><b>URL base:</b> {@code https://data-api.polymarket.com}
 *
 * <p><b>Responsabilidades:</b>
 * <ul>
 *   <li>Buscar leaderboard de traders por período e critério</li>
 *   <li>Buscar posições abertas de um trader pelo wallet address</li>
 *   <li>Buscar histórico de trades de um trader</li>
 * </ul>
 */
@Component
public class DataApiClient {

    private static final Logger log = LoggerFactory.getLogger(DataApiClient.class);

    private final WebClient dataWebClient;

    public DataApiClient(@Qualifier("dataWebClient") WebClient dataWebClient) {
        this.dataWebClient = dataWebClient;
    }

    /**
     * Busca o leaderboard de traders do Polymarket.
     *
     * @param period  período: "all", "1d", "7d", "30d"
     * @param limit   máximo de traders retornados
     */
    @CircuitBreaker(name = "polymarket-data", fallbackMethod = "leaderboardFallback")
    public List<DataLeaderboardEntryDto> fetchLeaderboard(String period, int limit) {
        log.debug("Buscando leaderboard: period={}, limit={}", period, limit);

        return dataWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/leaderboard")
                        .queryParam("period", period)
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DataLeaderboardEntryDto>>() {})
                .block();
    }

    /**
     * Busca as posições abertas de um trader pelo wallet address.
     *
     * @param walletAddress  endereço Ethereum do trader
     */
    @CircuitBreaker(name = "polymarket-data", fallbackMethod = "positionsFallback")
    public List<DataPositionDto> fetchPositions(String walletAddress) {
        log.debug("Buscando posições do trader: {}", walletAddress);

        return dataWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/positions")
                        .queryParam("user", walletAddress)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DataPositionDto>>() {})
                .block();
    }

    /**
     * Busca o histórico de trades de um trader.
     *
     * @param walletAddress  endereço Ethereum do trader
     */
    @CircuitBreaker(name = "polymarket-data", fallbackMethod = "tradesFallback")
    public List<DataPositionDto> fetchTrades(String walletAddress) {
        log.debug("Buscando trades do trader: {}", walletAddress);

        return dataWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/trades")
                        .queryParam("user", walletAddress)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DataPositionDto>>() {})
                .block();
    }

    // ── Fallbacks ────────────────────────────────────────────────────────────

    private List<DataLeaderboardEntryDto> leaderboardFallback(String period, int limit, Exception ex) {
        log.warn("Circuit Breaker aberto para Data API (leaderboard): {}", ex.getMessage());
        throw new PolymarketApiException("Data API indisponível — leaderboard", ex);
    }

    private List<DataPositionDto> positionsFallback(String walletAddress, Exception ex) {
        log.warn("Circuit Breaker aberto para Data API (positions {}): {}", walletAddress, ex.getMessage());
        throw new PolymarketApiException("Data API indisponível — positions", ex);
    }

    private List<DataPositionDto> tradesFallback(String walletAddress, Exception ex) {
        log.warn("Circuit Breaker aberto para Data API (trades {}): {}", walletAddress, ex.getMessage());
        throw new PolymarketApiException("Data API indisponível — trades", ex);
    }
}

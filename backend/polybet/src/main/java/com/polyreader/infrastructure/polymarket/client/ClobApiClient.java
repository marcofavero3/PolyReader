package com.polyreader.infrastructure.polymarket.client;

import com.polyreader.domain.exception.PolymarketApiException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Client para a CLOB API do Polymarket (Central Limit Order Book).
 *
 * <p><b>URL base:</b> {@code https://clob.polymarket.com}
 *
 * <p><b>Responsabilidades:</b>
 * <ul>
 *   <li>Buscar preço atual de um token (YES ou NO side)</li>
 *   <li>Buscar spread atual de um token</li>
 *   <li>Buscar histórico de preços para cálculo de TrendScore</li>
 * </ul>
 *
 * <p><b>Sobre token_id:</b> O Polymarket representa cada lado de um mercado
 * como um token ERC-1155 distinto. O conditionId do mercado mapeia para
 * dois token_ids: um para YES e outro para NO.
 */
@Component
public class ClobApiClient {

    private static final Logger log = LoggerFactory.getLogger(ClobApiClient.class);

    private final WebClient clobWebClient;

    public ClobApiClient(@Qualifier("clobWebClient") WebClient clobWebClient) {
        this.clobWebClient = clobWebClient;
    }

    /**
     * Busca o preço atual de compra de um token.
     *
     * @param tokenId  ID do token (YES ou NO side)
     * @param side     "buy" ou "sell"
     */
    @CircuitBreaker(name = "polymarket-clob", fallbackMethod = "priceFallback")
    public ClobPriceDto fetchPrice(String tokenId, String side) {
        log.debug("Buscando preço: tokenId={}, side={}", tokenId, side);

        return clobWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/price")
                        .queryParam("token_id", tokenId)
                        .queryParam("side", side)
                        .build())
                .retrieve()
                .bodyToMono(ClobPriceDto.class)
                .block();
    }

    /**
     * Busca o spread atual de um token (diferença bid-ask).
     *
     * @param tokenId  ID do token
     */
    @CircuitBreaker(name = "polymarket-clob", fallbackMethod = "spreadFallback")
    public ClobSpreadDto fetchSpread(String tokenId) {
        log.debug("Buscando spread: tokenId={}", tokenId);

        return clobWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/spread")
                        .queryParam("token_id", tokenId)
                        .build())
                .retrieve()
                .bodyToMono(ClobSpreadDto.class)
                .block();
    }

    /**
     * Busca o histórico de preços de um mercado para análise de tendência.
     *
     * @param conditionId  ID da condição do mercado
     * @param interval     intervalo de agregação (ex: "1h")
     * @param fidelity     fidelidade dos dados
     */
    @CircuitBreaker(name = "polymarket-clob", fallbackMethod = "priceHistoryFallback")
    public ClobPriceHistoryDto fetchPriceHistory(String conditionId, String interval, int fidelity) {
        log.debug("Buscando histórico de preços: conditionId={}", conditionId);

        return clobWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/prices-history")
                        .queryParam("market", conditionId)
                        .queryParam("interval", interval)
                        .queryParam("fidelity", fidelity)
                        .build())
                .retrieve()
                .bodyToMono(ClobPriceHistoryDto.class)
                .block();
    }

    // ── Fallbacks ────────────────────────────────────────────────────────────

    private ClobPriceDto priceFallback(String tokenId, String side, Exception ex) {
        log.warn("Circuit Breaker aberto para CLOB API (price {}): {}", tokenId, ex.getMessage());
        throw new PolymarketApiException("CLOB API indisponível — price", ex);
    }

    private ClobSpreadDto spreadFallback(String tokenId, Exception ex) {
        log.warn("Circuit Breaker aberto para CLOB API (spread {}): {}", tokenId, ex.getMessage());
        throw new PolymarketApiException("CLOB API indisponível — spread", ex);
    }

    private ClobPriceHistoryDto priceHistoryFallback(String conditionId, String interval, int fidelity, Exception ex) {
        log.warn("Circuit Breaker aberto para CLOB API (history {}): {}", conditionId, ex.getMessage());
        throw new PolymarketApiException("CLOB API indisponível — price history", ex);
    }
}

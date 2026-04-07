package com.polyreader.infrastructure.polymarket.client;

import com.polyreader.domain.exception.PolymarketApiException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

/**
 * Client para a Gamma API do Polymarket.
 *
 * <p><b>URL base:</b> {@code https://gamma-api.polymarket.com}
 *
 * <p><b>Responsabilidades:</b>
 * <ul>
 *   <li>Listar mercados ativos com paginação</li>
 *   <li>Buscar detalhe de um mercado por conditionId</li>
 *   <li>Listar eventos</li>
 * </ul>
 *
 * <p><b>Resiliência:</b> Todas as chamadas são protegidas pelo Circuit Breaker
 * {@code polymarket-gamma}. Após 50% de falhas em 10 chamadas, o circuit abre
 * por 30 segundos, retornando {@link PolymarketApiException} imediatamente.
 *
 * <p><b>Por que retornamos Mono e blockamos nos jobs?</b>
 * Os jobs (@Scheduled) rodam em thread pool bloqueante. Poderíamos manter
 * reativo até o fim, mas isso exigiria scheduler reativo — adicionando
 * complexidade sem benefício real para jobs de background que já têm
 * seu próprio isolamento de thread. Usamos .block() nos services dos jobs.
 */
@Component
public class GammaApiClient {

    private static final Logger log = LoggerFactory.getLogger(GammaApiClient.class);

    private final WebClient gammaWebClient;

    public GammaApiClient(@Qualifier("gammaWebClient") WebClient gammaWebClient) {
        this.gammaWebClient = gammaWebClient;
    }

    /**
     * Busca mercados ativos do Polymarket com paginação offset-based.
     *
     * @param limit   máximo de mercados por página
     * @param offset  deslocamento para paginação
     * @return lista de DTOs de mercado da API
     */
    @CircuitBreaker(name = "polymarket-gamma", fallbackMethod = "marketsListFallback")
    public List<GammaMarketDto> fetchActiveMarkets(int limit, int offset) {
        log.debug("Buscando mercados ativos: limit={}, offset={}", limit, offset);

        return gammaWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/markets")
                        .queryParam("active", true)
                        .queryParam("closed", false)
                        .queryParam("limit", limit)
                        .queryParam("offset", offset)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<GammaMarketDto>>() {})
                .block();
    }

    /**
     * Busca detalhe de um mercado específico pelo conditionId.
     */
    @CircuitBreaker(name = "polymarket-gamma", fallbackMethod = "marketDetailFallback")
    public GammaMarketDto fetchMarketByConditionId(String conditionId) {
        log.debug("Buscando mercado: conditionId={}", conditionId);

        return gammaWebClient.get()
                .uri("/markets/{conditionId}", conditionId)
                .retrieve()
                .bodyToMono(GammaMarketDto.class)
                .block();
    }

    // ── Fallbacks do Circuit Breaker ─────────────────────────────────────────

    private List<GammaMarketDto> marketsListFallback(int limit, int offset, Exception ex) {
        log.warn("Circuit Breaker aberto para Gamma API (markets list): {}", ex.getMessage());
        throw new PolymarketApiException("Gamma API indisponível — circuit breaker aberto", ex);
    }

    private GammaMarketDto marketDetailFallback(String conditionId, Exception ex) {
        log.warn("Circuit Breaker aberto para Gamma API (market detail: {}): {}",
                conditionId, ex.getMessage());
        throw new PolymarketApiException("Gamma API indisponível — circuit breaker aberto", ex);
    }
}

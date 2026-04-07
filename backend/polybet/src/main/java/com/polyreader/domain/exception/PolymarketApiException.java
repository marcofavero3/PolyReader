package com.polyreader.domain.exception;

/**
 * Lançada quando uma das APIs do Polymarket está indisponível ou retorna erro.
 * Mapeada para HTTP 503 Service Unavailable.
 *
 * <p>Complementada pelo Circuit Breaker do Resilience4j — após N falhas
 * consecutivas, o circuit abre e esta exceção é lançada diretamente
 * sem nem tentar chamar a API, protegendo o sistema de cascata de falhas.
 */
public class PolymarketApiException extends RuntimeException {

    public PolymarketApiException(String message) {
        super("API do Polymarket indisponível: " + message);
    }

    public PolymarketApiException(String message, Throwable cause) {
        super("API do Polymarket indisponível: " + message, cause);
    }
}

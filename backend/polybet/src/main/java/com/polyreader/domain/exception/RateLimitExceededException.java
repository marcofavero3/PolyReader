package com.polyreader.domain.exception;

/**
 * Lançada quando o rate limit de login por IP é excedido.
 * Mapeada para HTTP 429 Too Many Requests.
 */
public class RateLimitExceededException extends RuntimeException {

    public RateLimitExceededException() {
        super("Muitas tentativas de login. Aguarde 1 minuto e tente novamente.");
    }
}

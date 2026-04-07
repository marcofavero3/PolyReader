package com.polyreader.domain.exception;

/**
 * Lançada quando um JWT expirou.
 * Mapeada para HTTP 401 Unauthorized.
 */
public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException() {
        super("O token de acesso expirou. Utilize o refresh token para obter um novo.");
    }
}

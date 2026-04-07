package com.polyreader.domain.exception;

/**
 * Lançada quando o refresh token foi revogado (logout) ou já foi utilizado
 * (Refresh Token Rotation — cada token só pode ser usado uma vez).
 * Mapeada para HTTP 401 Unauthorized.
 */
public class TokenRevokedException extends RuntimeException {

    public TokenRevokedException() {
        super("O refresh token foi revogado ou já foi utilizado. Faça login novamente.");
    }
}

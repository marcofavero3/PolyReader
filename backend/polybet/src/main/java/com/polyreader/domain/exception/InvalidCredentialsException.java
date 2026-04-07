package com.polyreader.domain.exception;

/**
 * Lançada quando email ou senha são inválidos no login.
 * Mapeada para HTTP 401 Unauthorized.
 *
 * <p>Propositalmente genérica: não revela se o email existe ou não,
 * evitando user enumeration attacks.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Credenciais inválidas. Verifique seu e-mail e senha.");
    }
}

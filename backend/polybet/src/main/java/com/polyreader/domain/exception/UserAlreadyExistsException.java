package com.polyreader.domain.exception;

/**
 * Lançada quando se tenta registrar um e-mail já cadastrado.
 * Mapeada pelo ControllerAdvice para HTTP 409 Conflict.
 *
 * <p><b>Por que no domínio?</b> A regra "email deve ser único" é uma
 * regra de negócio, não uma restrição técnica. O domínio a define;
 * a infraestrutura detecta a violação e lança esta exceção.
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String email) {
        super("Usuário com e-mail '" + email + "' já está cadastrado.");
    }
}

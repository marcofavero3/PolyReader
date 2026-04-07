package com.polyreader.domain.valueobject;

/**
 * Papel do usuário no sistema.
 *
 * <p>Value Object imutável — enum é a representação ideal pois
 * o conjunto de roles é finito e fechado.
 */
public enum UserRole {
    USER,
    ADMIN
}

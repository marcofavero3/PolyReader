package com.polyreader.domain.exception;

/**
 * Lançada quando um recurso não é encontrado no banco.
 * Mapeada para HTTP 404 Not Found.
 *
 * <p>Genérica o suficiente para cobrir User, Trader, Market, etc.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, String identifier) {
        super(resourceName + " não encontrado com identificador: " + identifier);
    }
}

package com.polyreader.domain.valueobject;

/**
 * Resultado final de resolução de um mercado.
 *
 * <p>Nulo enquanto o mercado não for resolvido.
 * Após resolução, indica qual lado ganhou.
 */
public enum ResolutionValue {
    YES,
    NO
}

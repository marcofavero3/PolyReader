package com.polyreader.domain.valueobject;

/**
 * Nível de confiança de uma posição de trader.
 *
 * <p>Calculado no factory method de {@code TraderPosition} comparando
 * o valor investido com a média histórica do trader:
 * <ul>
 *   <li>{@code HIGH} — investido &gt; 2x a média: trader muito confiante</li>
 *   <li>{@code MEDIUM} — 0.8x a 2x: comportamento normal</li>
 *   <li>{@code LOW} — &lt; 0.8x: entrada cautelosa / teste de mercado</li>
 * </ul>
 *
 * <p>Este valor é exibido na UI para ajudar o usuário a ponderar o sinal.
 */
public enum ConfidenceLevel {
    HIGH,
    MEDIUM,
    LOW
}

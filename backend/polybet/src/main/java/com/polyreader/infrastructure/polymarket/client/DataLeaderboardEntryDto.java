package com.polyreader.infrastructure.polymarket.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * DTO de entrada do leaderboard da Data API.
 *
 * <p>Representa um trader no ranking do Polymarket.
 * Os campos de performance são pré-calculados pela própria API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DataLeaderboardEntryDto(

        @JsonProperty("name")
        String name,

        /**
         * Endereço Ethereum do trader — o identificador único on-chain.
         * Pode vir como "pseudoAddress" ou "proxyWallet" dependendo da versão da API.
         */
        @JsonProperty("pseudoAddress")
        String pseudoAddress,

        @JsonProperty("proxyWallet")
        String proxyWallet,

        /**
         * Lucro total em USD.
         */
        @JsonProperty("pnl")
        BigDecimal pnl,

        /**
         * ROI calculado com custo real de entrada.
         * A API retorna em decimal: 1.5 = 150% de retorno.
         */
        @JsonProperty("roi")
        BigDecimal roi,

        @JsonProperty("volume")
        BigDecimal volume,

        @JsonProperty("tradesCount")
        Integer tradesCount
) {
    /**
     * Retorna o wallet address preferindo proxyWallet sobre pseudoAddress.
     * Ambos podem identificar o trader na API.
     */
    public String getEffectiveWalletAddress() {
        return proxyWallet != null ? proxyWallet : pseudoAddress;
    }
}

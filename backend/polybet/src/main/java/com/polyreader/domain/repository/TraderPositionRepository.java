package com.polyreader.domain.repository;

import com.polyreader.domain.entity.TraderPosition;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de repositório para {@link TraderPosition}.
 */
public interface TraderPositionRepository {

    TraderPosition save(TraderPosition position);

    List<TraderPosition> saveAll(List<TraderPosition> positions);

    Optional<TraderPosition> findById(UUID id);

    /**
     * Busca posições abertas de um trader específico.
     */
    List<TraderPosition> findOpenByTraderWalletAddress(String walletAddress);

    /**
     * Busca posições abertas de um mercado específico.
     * Usado pelo {@code SmartMoneyScore} para identificar quais top traders
     * estão posicionados naquele mercado.
     */
    List<TraderPosition> findOpenByMarketConditionId(String conditionId);

    /**
     * Busca posições abertas de um trader em todos os mercados.
     * Usado para calcular o valor médio de investimento do trader.
     */
    List<TraderPosition> findAllOpenByTraderWalletAddress(String walletAddress);
}

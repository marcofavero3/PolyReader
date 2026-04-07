package com.polyreader.domain.repository;

import com.polyreader.domain.entity.Trader;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de repositório para {@link Trader}.
 */
public interface TraderRepository {

    Trader save(Trader trader);

    List<Trader> saveAll(List<Trader> traders);

    Optional<Trader> findById(UUID id);

    Optional<Trader> findByWalletAddress(String walletAddress);

    boolean existsByWalletAddress(String walletAddress);

    List<Trader> findAllActive();

    /**
     * Busca os N traders com maior ROI — usado pelo SmartMoneyScore.
     */
    List<Trader> findTopByRoi(int limit);
}

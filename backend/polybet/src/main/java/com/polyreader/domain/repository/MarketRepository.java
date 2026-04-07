package com.polyreader.domain.repository;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.valueobject.MarketCategory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de repositório para {@link Market}.
 */
public interface MarketRepository {

    Market save(Market market);

    List<Market> saveAll(List<Market> markets);

    Optional<Market> findById(UUID id);

    Optional<Market> findByPolymarketConditionId(String conditionId);

    List<Market> findAllActive();

    List<Market> findActiveByCategory(MarketCategory category);

    /**
     * Busca os N mercados com maior volume nas últimas 24h.
     * Usado pelo job {@code recordPriceSnapshots} para limitar coleta.
     */
    List<Market> findTopByVolume24h(int limit);

    boolean existsByPolymarketConditionId(String conditionId);
}

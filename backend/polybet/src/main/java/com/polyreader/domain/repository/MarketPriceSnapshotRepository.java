package com.polyreader.domain.repository;

import com.polyreader.domain.entity.MarketPriceSnapshot;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Port de repositório para {@link MarketPriceSnapshot}.
 */
public interface MarketPriceSnapshotRepository {

    MarketPriceSnapshot save(MarketPriceSnapshot snapshot);

    List<MarketPriceSnapshot> saveAll(List<MarketPriceSnapshot> snapshots);

    /**
     * Busca o snapshot mais próximo de um momento no passado para um mercado.
     * Usado para calcular TrendScore comparando preço atual vs 6h atrás.
     *
     * @param conditionId  identificador do mercado
     * @param approximateTime  momento de referência (ex: Instant.now().minus(6h))
     */
    Optional<MarketPriceSnapshot> findClosestToTime(String conditionId, Instant approximateTime);

    /**
     * Busca os snapshots recentes de um mercado para exibição no detalhe.
     */
    List<MarketPriceSnapshot> findRecentByMarket(String conditionId, int limit);
}

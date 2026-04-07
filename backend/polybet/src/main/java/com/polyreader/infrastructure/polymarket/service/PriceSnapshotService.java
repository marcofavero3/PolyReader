package com.polyreader.infrastructure.polymarket.service;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.MarketPriceSnapshot;
import com.polyreader.domain.repository.MarketPriceSnapshotRepository;
import com.polyreader.domain.repository.MarketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Grava snapshots de preço dos mercados mais ativos a cada hora.
 *
 * <p>Apenas os top 200 mercados por volume 24h são snapshotados — isso
 * mantém o volume de dados controlado enquanto garante dados históricos
 * para todos os mercados que importam para o motor de scoring.
 */
@Service
public class PriceSnapshotService {

    private static final Logger log = LoggerFactory.getLogger(PriceSnapshotService.class);
    private static final int TOP_MARKETS_LIMIT = 200;

    private final MarketRepository marketRepository;
    private final MarketPriceSnapshotRepository snapshotRepository;

    public PriceSnapshotService(MarketRepository marketRepository,
                                MarketPriceSnapshotRepository snapshotRepository) {
        this.marketRepository = marketRepository;
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional
    public void recordSnapshots() {
        List<Market> topMarkets = marketRepository.findTopByVolume24h(TOP_MARKETS_LIMIT);
        log.info("Gravando snapshots para {} mercados", topMarkets.size());

        List<MarketPriceSnapshot> snapshots = topMarkets.stream()
                .map(market -> MarketPriceSnapshot.create(
                        market,
                        market.getCurrentPriceYes(),
                        market.getCurrentPriceNo(),
                        market.getVolume24h()
                ))
                .toList();

        snapshotRepository.saveAll(snapshots);
        log.info("{} snapshots gravados com sucesso", snapshots.size());
    }
}

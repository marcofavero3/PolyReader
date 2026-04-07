package com.polyreader.infrastructure.polymarket.service;

import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.repository.TraderRepository;
import com.polyreader.infrastructure.polymarket.client.DataApiClient;
import com.polyreader.infrastructure.polymarket.client.DataLeaderboardEntryDto;
import com.polyreader.infrastructure.polymarket.mapper.PolymarketDomainMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço de sincronização do leaderboard do Polymarket.
 *
 * <p>Busca os top traders e upserta no banco.
 * Idempotente: rodar múltiplas vezes com os mesmos dados não cria duplicatas.
 */
@Service
public class LeaderboardSyncService {

    private static final Logger log = LoggerFactory.getLogger(LeaderboardSyncService.class);
    private static final int LEADERBOARD_LIMIT = 100;
    private static final String PERIOD_ALL = "all";

    private final DataApiClient dataApiClient;
    private final TraderRepository traderRepository;
    private final PolymarketDomainMapper mapper;

    public LeaderboardSyncService(DataApiClient dataApiClient,
                                  TraderRepository traderRepository,
                                  PolymarketDomainMapper mapper) {
        this.dataApiClient = dataApiClient;
        this.traderRepository = traderRepository;
        this.mapper = mapper;
    }

    /**
     * Sincroniza o leaderboard — chamado a cada 30 minutos pelo scheduler.
     */
    @Transactional
    public void sync() {
        log.info("Iniciando sincronização do leaderboard (top {})", LEADERBOARD_LIMIT);

        List<DataLeaderboardEntryDto> entries = dataApiClient.fetchLeaderboard(PERIOD_ALL, LEADERBOARD_LIMIT);

        if (entries == null || entries.isEmpty()) {
            log.warn("Leaderboard retornou vazio da API");
            return;
        }

        int created = 0, updated = 0;

        for (DataLeaderboardEntryDto entry : entries) {
            String wallet = entry.getEffectiveWalletAddress();
            if (wallet == null || wallet.isBlank()) continue;

            var existingOpt = traderRepository.findByWalletAddress(wallet.toLowerCase());

            if (existingOpt.isPresent()) {
                Trader existing = existingOpt.get();
                existing.updateMetrics(
                        entry.name(),
                        entry.pnl() != null ? entry.pnl() : java.math.BigDecimal.ZERO,
                        entry.roi() != null ? entry.roi() : java.math.BigDecimal.ZERO,
                        entry.volume() != null ? entry.volume() : java.math.BigDecimal.ZERO,
                        entry.tradesCount() != null ? entry.tradesCount() : 0
                );
                traderRepository.save(existing);
                updated++;
            } else {
                Trader newTrader = mapper.toTrader(entry);
                if (newTrader != null) {
                    traderRepository.save(newTrader);
                    created++;
                }
            }
        }

        log.info("Leaderboard sincronizado: {} criados, {} atualizados", created, updated);
    }
}

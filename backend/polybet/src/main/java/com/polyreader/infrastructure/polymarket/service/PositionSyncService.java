package com.polyreader.infrastructure.polymarket.service;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.TraderPosition;
import com.polyreader.domain.repository.MarketRepository;
import com.polyreader.domain.repository.TraderPositionRepository;
import com.polyreader.domain.repository.TraderRepository;
import com.polyreader.infrastructure.polymarket.client.DataApiClient;
import com.polyreader.infrastructure.polymarket.client.DataPositionDto;
import com.polyreader.infrastructure.polymarket.mapper.PolymarketDomainMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Serviço de sincronização de posições dos traders.
 *
 * <p>Para cada trader ativo, busca posições abertas na Data API
 * e persiste/atualiza no banco com cálculo automático de ConfidenceLevel.
 */
@Service
public class PositionSyncService {

    private static final Logger log = LoggerFactory.getLogger(PositionSyncService.class);

    private final DataApiClient dataApiClient;
    private final TraderRepository traderRepository;
    private final MarketRepository marketRepository;
    private final TraderPositionRepository positionRepository;
    private final PolymarketDomainMapper mapper;

    public PositionSyncService(DataApiClient dataApiClient,
                               TraderRepository traderRepository,
                               MarketRepository marketRepository,
                               TraderPositionRepository positionRepository,
                               PolymarketDomainMapper mapper) {
        this.dataApiClient = dataApiClient;
        this.traderRepository = traderRepository;
        this.marketRepository = marketRepository;
        this.positionRepository = positionRepository;
        this.mapper = mapper;
    }

    /**
     * Sincroniza posições de todos os traders ativos — chamado a cada 20 minutos.
     */
    @Transactional
    public void sync() {
        List<Trader> activeTraders = traderRepository.findAllActive();
        log.info("Sincronizando posições de {} traders ativos", activeTraders.size());

        int totalSynced = 0;

        for (Trader trader : activeTraders) {
            try {
                totalSynced += syncTraderPositions(trader);
            } catch (Exception e) {
                log.warn("Falha ao sincronizar posições do trader {}: {}",
                        trader.getWalletAddress(), e.getMessage());
            }
        }

        log.info("Posições sincronizadas: {} no total", totalSynced);
    }

    private int syncTraderPositions(Trader trader) {
        List<DataPositionDto> positions = dataApiClient.fetchPositions(trader.getWalletAddress());
        if (positions == null || positions.isEmpty()) return 0;

        // Calcula média de investimento do trader (para ConfidenceLevel)
        BigDecimal avgInvestment = calculateAvgInvestment(positions);

        int synced = 0;
        for (DataPositionDto dto : positions) {
            if (dto.conditionId() == null || !Boolean.TRUE.equals(dto.isOpen())) continue;

            Optional<Market> marketOpt = marketRepository.findByPolymarketConditionId(dto.conditionId());
            if (marketOpt.isEmpty()) {
                log.debug("Mercado não encontrado localmente: {}", dto.conditionId());
                continue;
            }

            Market market = marketOpt.get();
            TraderPosition position = mapper.toTraderPosition(dto, trader, market, avgInvestment);
            if (position != null) {
                positionRepository.save(position);
                synced++;
            }
        }

        return synced;
    }

    /**
     * Calcula a média do valor investido por posição do trader.
     * Usado como baseline para o cálculo de ConfidenceLevel.
     */
    private BigDecimal calculateAvgInvestment(List<DataPositionDto> positions) {
        if (positions.isEmpty()) return BigDecimal.ZERO;
        BigDecimal total = positions.stream()
                .filter(p -> p.size() != null)
                .map(DataPositionDto::size)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(positions.size()), 2, RoundingMode.HALF_UP);
    }
}

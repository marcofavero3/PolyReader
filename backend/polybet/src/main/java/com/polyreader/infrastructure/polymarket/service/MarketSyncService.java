package com.polyreader.infrastructure.polymarket.service;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.repository.MarketRepository;
import com.polyreader.infrastructure.polymarket.client.GammaApiClient;
import com.polyreader.infrastructure.polymarket.client.GammaMarketDto;
import com.polyreader.infrastructure.polymarket.mapper.PolymarketDomainMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Serviço de sincronização de mercados ativos do Polymarket.
 *
 * <p>Faz paginação pela Gamma API até buscar todos os mercados ativos.
 * Upserta no banco — idempotente.
 */
@Service
public class MarketSyncService {

    private static final Logger log = LoggerFactory.getLogger(MarketSyncService.class);
    private static final int PAGE_SIZE = 100;
    private static final int MAX_PAGES = 20; // Limita em 2000 mercados por sync

    private final GammaApiClient gammaApiClient;
    private final MarketRepository marketRepository;
    private final PolymarketDomainMapper mapper;

    public MarketSyncService(GammaApiClient gammaApiClient,
                             MarketRepository marketRepository,
                             PolymarketDomainMapper mapper) {
        this.gammaApiClient = gammaApiClient;
        this.marketRepository = marketRepository;
        this.mapper = mapper;
    }

    /**
     * Sincroniza mercados ativos — chamado a cada 15 minutos.
     */
    @Transactional
    public void sync() {
        log.info("Iniciando sincronização de mercados ativos");

        int offset = 0;
        int totalCreated = 0, totalUpdated = 0;

        for (int page = 0; page < MAX_PAGES; page++) {
            List<GammaMarketDto> dtos = gammaApiClient.fetchActiveMarkets(PAGE_SIZE, offset);

            if (dtos == null || dtos.isEmpty()) break;

            for (GammaMarketDto dto : dtos) {
                if (dto.conditionId() == null) continue;

                var existing = marketRepository.findByPolymarketConditionId(dto.conditionId());

                if (existing.isPresent()) {
                    Market market = existing.get();
                    BigDecimal priceYes = extractPrice(dto, true);
                    BigDecimal priceNo = extractPrice(dto, false);
                    BigDecimal volume = dto.volume24hr() != null ? dto.volume24hr() : BigDecimal.ZERO;
                    BigDecimal liquidity = dto.liquidityNum() != null ? dto.liquidityNum() : BigDecimal.ZERO;
                    BigDecimal spread = dto.spread() != null ? dto.spread() : BigDecimal.ZERO;
                    market.updateMarketData(priceYes, priceNo, volume, liquidity, spread);
                    marketRepository.save(market);
                    totalUpdated++;
                } else {
                    Market newMarket = mapper.toMarket(dto);
                    if (newMarket != null) {
                        marketRepository.save(newMarket);
                        totalCreated++;
                    }
                }
            }

            offset += PAGE_SIZE;
            if (dtos.size() < PAGE_SIZE) break; // Última página
        }

        log.info("Mercados sincronizados: {} criados, {} atualizados", totalCreated, totalUpdated);
    }

    private BigDecimal extractPrice(GammaMarketDto dto, boolean yes) {
        if (dto.outcomePrices() != null && dto.outcomePrices().size() > (yes ? 0 : 1)) {
            try {
                return new BigDecimal(dto.outcomePrices().get(yes ? 0 : 1));
            } catch (NumberFormatException ignored) {}
        }
        return new BigDecimal("0.5");
    }
}

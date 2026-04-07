package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.TraderPosition;
import com.polyreader.domain.repository.TraderPositionRepository;
import com.polyreader.infrastructure.persistence.entity.TraderPositionJpaEntity;
import com.polyreader.infrastructure.persistence.repository.MarketJpaRepository;
import com.polyreader.infrastructure.persistence.repository.TraderJpaRepository;
import com.polyreader.infrastructure.persistence.repository.TraderPositionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TraderPositionRepositoryAdapter implements TraderPositionRepository {

    private final TraderPositionJpaRepository positionJpa;
    private final TraderJpaRepository traderJpa;
    private final MarketJpaRepository marketJpa;
    private final TraderRepositoryAdapter traderAdapter;
    private final MarketRepositoryAdapter marketAdapter;

    public TraderPositionRepositoryAdapter(TraderPositionJpaRepository positionJpa,
                                           TraderJpaRepository traderJpa,
                                           MarketJpaRepository marketJpa,
                                           TraderRepositoryAdapter traderAdapter,
                                           MarketRepositoryAdapter marketAdapter) {
        this.positionJpa = positionJpa;
        this.traderJpa = traderJpa;
        this.marketJpa = marketJpa;
        this.traderAdapter = traderAdapter;
        this.marketAdapter = marketAdapter;
    }

    @Override
    public TraderPosition save(TraderPosition position) {
        return toDomain(positionJpa.save(toJpa(position)));
    }

    @Override
    public List<TraderPosition> saveAll(List<TraderPosition> positions) {
        return positionJpa.saveAll(positions.stream().map(this::toJpa).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<TraderPosition> findById(UUID id) {
        return positionJpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<TraderPosition> findOpenByTraderWalletAddress(String walletAddress) {
        return traderJpa.findByWalletAddress(walletAddress)
                .map(t -> positionJpa.findByTraderIdAndOpenTrue(t.getId())
                        .stream().map(this::toDomain).toList())
                .orElse(List.of());
    }

    @Override
    public List<TraderPosition> findOpenByMarketConditionId(String conditionId) {
        return marketJpa.findByPolymarketConditionId(conditionId)
                .map(m -> positionJpa.findByMarketIdAndOpenTrue(m.getId())
                        .stream().map(this::toDomain).toList())
                .orElse(List.of());
    }

    @Override
    public List<TraderPosition> findAllOpenByTraderWalletAddress(String walletAddress) {
        return traderJpa.findByWalletAddress(walletAddress)
                .map(t -> positionJpa.findByTraderIdAndOpenTrue(t.getId())
                        .stream().map(this::toDomain).toList())
                .orElse(List.of());
    }

    private TraderPositionJpaEntity toJpa(TraderPosition p) {
        return TraderPositionJpaEntity.builder()
                .id(p.getId()).traderId(p.getTrader().getId()).marketId(p.getMarket().getId())
                .side(p.getSide()).entryPrice(p.getEntryPrice()).currentPrice(p.getCurrentPrice())
                .investedAmount(p.getInvestedAmount()).currentProfit(p.getCurrentProfit())
                .currentRoi(p.getCurrentRoi()).confidenceLevel(p.getConfidenceLevel())
                .open(p.isOpen()).createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt())
                .build();
    }

    private TraderPosition toDomain(TraderPositionJpaEntity e) {
        // Lazy-load trader e market para reconstruir o objeto de domínio
        Trader trader = traderJpa.findById(e.getTraderId())
                .map(t -> new Trader(t.getId(), t.getWalletAddress(), t.getDisplayName(),
                        t.getTotalProfit(), t.getRealRoi(), t.getTotalVolume(),
                        t.getTotalTrades(), t.getLastSyncedAt(), t.isActive()))
                .orElseThrow();
        Market market = marketJpa.findById(e.getMarketId())
                .map(m -> new Market(m.getId(), m.getPolymarketConditionId(), m.getQuestion(),
                        m.getCategory(), m.getCurrentPriceYes(), m.getCurrentPriceNo(),
                        m.getVolume24h(), m.getTotalLiquidity(), m.getSpread(), m.getEndDate(),
                        m.isActive(), m.isResolved(), m.getResolutionValue(), m.getLastSyncedAt()))
                .orElseThrow();
        return new TraderPosition(e.getId(), trader, market, e.getSide(),
                e.getEntryPrice(), e.getCurrentPrice(), e.getInvestedAmount(),
                e.getCurrentProfit(), e.getCurrentRoi(), e.getConfidenceLevel(),
                e.isOpen(), e.getCreatedAt(), e.getUpdatedAt());
    }
}

package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.repository.MarketRepository;
import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.infrastructure.persistence.entity.MarketJpaEntity;
import com.polyreader.infrastructure.persistence.repository.MarketJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MarketRepositoryAdapter implements MarketRepository {

    private final MarketJpaRepository jpa;

    public MarketRepositoryAdapter(MarketJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Market save(Market market) {
        return toDomain(jpa.save(toJpa(market)));
    }

    @Override
    public List<Market> saveAll(List<Market> markets) {
        return jpa.saveAll(markets.stream().map(this::toJpa).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Market> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Market> findByPolymarketConditionId(String conditionId) {
        return jpa.findByPolymarketConditionId(conditionId).map(this::toDomain);
    }

    @Override
    public List<Market> findAllActive() {
        return jpa.findByActiveTrue().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Market> findActiveByCategory(MarketCategory category) {
        return jpa.findByActiveTrueAndCategory(category).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Market> findTopByVolume24h(int limit) {
        return jpa.findTopByVolume24hDesc(org.springframework.data.domain.PageRequest.of(0, limit))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByPolymarketConditionId(String conditionId) {
        return jpa.existsByPolymarketConditionId(conditionId);
    }

    private MarketJpaEntity toJpa(Market m) {
        return MarketJpaEntity.builder()
                .id(m.getId()).polymarketConditionId(m.getPolymarketConditionId())
                .question(m.getQuestion()).category(m.getCategory())
                .currentPriceYes(m.getCurrentPriceYes()).currentPriceNo(m.getCurrentPriceNo())
                .volume24h(m.getVolume24h()).totalLiquidity(m.getTotalLiquidity())
                .spread(m.getSpread()).endDate(m.getEndDate())
                .active(m.isActive()).resolved(m.isResolved())
                .resolutionValue(m.getResolutionValue()).lastSyncedAt(m.getLastSyncedAt())
                .build();
    }

    private Market toDomain(MarketJpaEntity e) {
        return new Market(e.getId(), e.getPolymarketConditionId(), e.getQuestion(),
                e.getCategory(), e.getCurrentPriceYes(), e.getCurrentPriceNo(),
                e.getVolume24h(), e.getTotalLiquidity(), e.getSpread(), e.getEndDate(),
                e.isActive(), e.isResolved(), e.getResolutionValue(), e.getLastSyncedAt());
    }
}

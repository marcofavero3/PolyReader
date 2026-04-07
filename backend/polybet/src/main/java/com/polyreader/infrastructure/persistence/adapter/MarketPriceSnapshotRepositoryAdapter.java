package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.MarketPriceSnapshot;
import com.polyreader.domain.repository.MarketPriceSnapshotRepository;
import com.polyreader.infrastructure.persistence.entity.MarketPriceSnapshotJpaEntity;
import com.polyreader.infrastructure.persistence.repository.MarketJpaRepository;
import com.polyreader.infrastructure.persistence.repository.MarketPriceSnapshotJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class MarketPriceSnapshotRepositoryAdapter implements MarketPriceSnapshotRepository {

    private final MarketPriceSnapshotJpaRepository snapshotJpa;
    private final MarketJpaRepository marketJpa;

    public MarketPriceSnapshotRepositoryAdapter(MarketPriceSnapshotJpaRepository snapshotJpa,
                                                MarketJpaRepository marketJpa) {
        this.snapshotJpa = snapshotJpa;
        this.marketJpa = marketJpa;
    }

    @Override
    public MarketPriceSnapshot save(MarketPriceSnapshot snapshot) {
        return toDomain(snapshotJpa.save(toJpa(snapshot)));
    }

    @Override
    public List<MarketPriceSnapshot> saveAll(List<MarketPriceSnapshot> snapshots) {
        return snapshotJpa.saveAll(snapshots.stream().map(this::toJpa).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<MarketPriceSnapshot> findClosestToTime(String conditionId, Instant approximateTime) {
        return marketJpa.findByPolymarketConditionId(conditionId)
                .flatMap(m -> snapshotJpa.findClosestToTime(m.getId(), approximateTime))
                .map(this::toDomain);
    }

    @Override
    public List<MarketPriceSnapshot> findRecentByMarket(String conditionId, int limit) {
        return marketJpa.findByPolymarketConditionId(conditionId)
                .map(m -> snapshotJpa.findRecentByMarketId(m.getId(), limit)
                        .stream().map(this::toDomain).toList())
                .orElse(List.of());
    }

    private MarketPriceSnapshotJpaEntity toJpa(MarketPriceSnapshot s) {
        return MarketPriceSnapshotJpaEntity.builder()
                .id(s.getId()).marketId(s.getMarket().getId())
                .priceYes(s.getPriceYes()).priceNo(s.getPriceNo())
                .volume(s.getVolume()).recordedAt(s.getRecordedAt()).build();
    }

    private MarketPriceSnapshot toDomain(MarketPriceSnapshotJpaEntity e) {
        Market market = marketJpa.findById(e.getMarketId())
                .map(m -> new Market(m.getId(), m.getPolymarketConditionId(), m.getQuestion(),
                        m.getCategory(), m.getCurrentPriceYes(), m.getCurrentPriceNo(),
                        m.getVolume24h(), m.getTotalLiquidity(), m.getSpread(), m.getEndDate(),
                        m.isActive(), m.isResolved(), m.getResolutionValue(), m.getLastSyncedAt()))
                .orElseThrow();
        return new MarketPriceSnapshot(e.getId(), market, e.getPriceYes(),
                e.getPriceNo(), e.getVolume(), e.getRecordedAt());
    }
}

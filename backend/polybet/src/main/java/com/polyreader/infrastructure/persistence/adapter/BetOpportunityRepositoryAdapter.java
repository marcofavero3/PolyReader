package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.BetOpportunity;
import com.polyreader.domain.entity.Market;
import com.polyreader.domain.repository.BetOpportunityRepository;
import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.Side;
import com.polyreader.infrastructure.persistence.entity.BetOpportunityJpaEntity;
import com.polyreader.infrastructure.persistence.repository.BetOpportunityJpaRepository;
import com.polyreader.infrastructure.persistence.repository.MarketJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class BetOpportunityRepositoryAdapter implements BetOpportunityRepository {

    private final BetOpportunityJpaRepository opportunityJpa;
    private final MarketJpaRepository marketJpa;

    public BetOpportunityRepositoryAdapter(BetOpportunityJpaRepository opportunityJpa,
                                           MarketJpaRepository marketJpa) {
        this.opportunityJpa = opportunityJpa;
        this.marketJpa = marketJpa;
    }

    @Override
    public BetOpportunity save(BetOpportunity opportunity) {
        return toDomain(opportunityJpa.save(toJpa(opportunity)));
    }

    @Override
    public List<BetOpportunity> saveAll(List<BetOpportunity> opportunities) {
        return opportunityJpa.saveAll(opportunities.stream().map(this::toJpa).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<BetOpportunity> findBest(MarketCategory category, BigDecimal minScore,
                                          Side side, BigDecimal minVolume, int page, int size) {
        String categoryStr = category != null ? category.name() : null;
        return opportunityJpa.findBestOpportunities(side, minScore, categoryStr, minVolume,
                        PageRequest.of(page, size))
                .stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteOldKeepingLatest(int keepCount) {
        opportunityJpa.deleteOldKeepingLatest(keepCount);
    }

    @Override
    public long count(UUID id) {
        return opportunityJpa.count();
    }

    private BetOpportunityJpaEntity toJpa(BetOpportunity b) {
        return BetOpportunityJpaEntity.builder()
                .id(b.getId()).marketId(b.getMarket().getId()).side(b.getSide())
                .overallScore(b.getOverallScore()).volumeScore(b.getVolumeScore())
                .liquidityScore(b.getLiquidityScore()).spreadScore(b.getSpreadScore())
                .traderScore(b.getTraderScore()).trendScore(b.getTrendScore())
                .smartMoneyRatio(b.getSmartMoneyRatio()).reasoning(b.getReasoning())
                .generatedAt(b.getGeneratedAt()).build();
    }

    private BetOpportunity toDomain(BetOpportunityJpaEntity e) {
        Market market = marketJpa.findById(e.getMarketId())
                .map(m -> new Market(m.getId(), m.getPolymarketConditionId(), m.getQuestion(),
                        m.getCategory(), m.getCurrentPriceYes(), m.getCurrentPriceNo(),
                        m.getVolume24h(), m.getTotalLiquidity(), m.getSpread(), m.getEndDate(),
                        m.isActive(), m.isResolved(), m.getResolutionValue(), m.getLastSyncedAt()))
                .orElseThrow();
        return new BetOpportunity(e.getId(), market, e.getSide(), e.getOverallScore(),
                e.getVolumeScore(), e.getLiquidityScore(), e.getSpreadScore(),
                e.getTraderScore(), e.getTrendScore(), e.getSmartMoneyRatio(),
                e.getReasoning(), e.getGeneratedAt());
    }
}

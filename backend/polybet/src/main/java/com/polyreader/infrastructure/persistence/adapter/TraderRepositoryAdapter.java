package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.repository.TraderRepository;
import com.polyreader.infrastructure.persistence.entity.TraderJpaEntity;
import com.polyreader.infrastructure.persistence.repository.TraderJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TraderRepositoryAdapter implements TraderRepository {

    private final TraderJpaRepository jpa;

    public TraderRepositoryAdapter(TraderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Trader save(Trader trader) {
        return toDomain(jpa.save(toJpa(trader)));
    }

    @Override
    public List<Trader> saveAll(List<Trader> traders) {
        return jpa.saveAll(traders.stream().map(this::toJpa).toList())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Trader> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Trader> findByWalletAddress(String walletAddress) {
        return jpa.findByWalletAddress(walletAddress).map(this::toDomain);
    }

    @Override
    public boolean existsByWalletAddress(String walletAddress) {
        return jpa.existsByWalletAddress(walletAddress);
    }

    @Override
    public List<Trader> findAllActive() {
        return jpa.findByActiveTrue().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Trader> findTopByRoi(int limit) {
        return jpa.findTopByRealRoiDesc(org.springframework.data.domain.PageRequest.of(0, limit))
                .stream().map(this::toDomain).toList();
    }

    private TraderJpaEntity toJpa(Trader t) {
        return TraderJpaEntity.builder()
                .id(t.getId()).walletAddress(t.getWalletAddress())
                .displayName(t.getDisplayName()).totalProfit(t.getTotalProfit())
                .realRoi(t.getRealRoi()).totalVolume(t.getTotalVolume())
                .totalTrades(t.getTotalTrades()).lastSyncedAt(t.getLastSyncedAt())
                .active(t.isActive()).build();
    }

    private Trader toDomain(TraderJpaEntity e) {
        return new Trader(e.getId(), e.getWalletAddress(), e.getDisplayName(),
                e.getTotalProfit(), e.getRealRoi(), e.getTotalVolume(),
                e.getTotalTrades(), e.getLastSyncedAt(), e.isActive());
    }
}

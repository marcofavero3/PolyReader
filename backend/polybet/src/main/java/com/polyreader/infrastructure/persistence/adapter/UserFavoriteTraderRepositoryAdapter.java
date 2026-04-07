package com.polyreader.infrastructure.persistence.adapter;

import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.User;
import com.polyreader.domain.entity.UserFavoriteTrader;
import com.polyreader.domain.repository.UserFavoriteTraderRepository;
import com.polyreader.infrastructure.persistence.entity.UserFavoriteTraderJpaEntity;
import com.polyreader.infrastructure.persistence.repository.TraderJpaRepository;
import com.polyreader.infrastructure.persistence.repository.UserFavoriteTraderJpaRepository;
import com.polyreader.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UserFavoriteTraderRepositoryAdapter implements UserFavoriteTraderRepository {

    private final UserFavoriteTraderJpaRepository jpa;
    private final UserJpaRepository userJpa;
    private final TraderJpaRepository traderJpa;

    public UserFavoriteTraderRepositoryAdapter(UserFavoriteTraderJpaRepository jpa,
                                               UserJpaRepository userJpa,
                                               TraderJpaRepository traderJpa) {
        this.jpa = jpa;
        this.userJpa = userJpa;
        this.traderJpa = traderJpa;
    }

    @Override
    public UserFavoriteTrader save(UserFavoriteTrader favorite) {
        UserFavoriteTraderJpaEntity entity = UserFavoriteTraderJpaEntity.builder()
                .id(favorite.getId()).userId(favorite.getUser().getId())
                .traderId(favorite.getTrader().getId()).createdAt(favorite.getCreatedAt()).build();
        return toDomain(jpa.save(entity));
    }

    @Override
    public void delete(UserFavoriteTrader favorite) {
        jpa.findByUserIdAndTraderId(favorite.getUser().getId(), favorite.getTrader().getId())
                .ifPresent(jpa::delete);
    }

    @Override
    public Optional<UserFavoriteTrader> findByUserIdAndTraderWalletAddress(UUID userId, String walletAddress) {
        return traderJpa.findByWalletAddress(walletAddress)
                .flatMap(t -> jpa.findByUserIdAndTraderId(userId, t.getId()))
                .map(this::toDomain);
    }

    @Override
    public List<UserFavoriteTrader> findByUserId(UUID userId) {
        return jpa.findByUserId(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByUserIdAndTraderWalletAddress(UUID userId, String walletAddress) {
        return traderJpa.findByWalletAddress(walletAddress)
                .map(t -> jpa.existsByUserIdAndTraderId(userId, t.getId()))
                .orElse(false);
    }

    private UserFavoriteTrader toDomain(UserFavoriteTraderJpaEntity e) {
        User user = userJpa.findById(e.getUserId())
                .map(u -> new User(u.getId(), u.getEmail(), u.getPasswordHash(),
                        u.getDisplayName(), u.getRole(), u.isActive(),
                        u.getCreatedAt(), u.getUpdatedAt()))
                .orElseThrow();
        Trader trader = traderJpa.findById(e.getTraderId())
                .map(t -> new Trader(t.getId(), t.getWalletAddress(), t.getDisplayName(),
                        t.getTotalProfit(), t.getRealRoi(), t.getTotalVolume(),
                        t.getTotalTrades(), t.getLastSyncedAt(), t.isActive()))
                .orElseThrow();
        return new UserFavoriteTrader(e.getId(), user, trader, e.getCreatedAt());
    }
}

package com.polyreader.domain.repository;

import com.polyreader.domain.entity.UserFavoriteTrader;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de repositório para {@link UserFavoriteTrader}.
 */
public interface UserFavoriteTraderRepository {

    UserFavoriteTrader save(UserFavoriteTrader favorite);

    void delete(UserFavoriteTrader favorite);

    Optional<UserFavoriteTrader> findByUserIdAndTraderWalletAddress(UUID userId, String walletAddress);

    List<UserFavoriteTrader> findByUserId(UUID userId);

    boolean existsByUserIdAndTraderWalletAddress(UUID userId, String walletAddress);
}

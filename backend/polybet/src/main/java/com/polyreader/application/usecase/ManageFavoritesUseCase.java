package com.polyreader.application.usecase;

import com.polyreader.application.dto.response.TraderResponse;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.User;
import com.polyreader.domain.entity.UserFavoriteTrader;
import com.polyreader.domain.exception.ResourceNotFoundException;
import com.polyreader.domain.repository.TraderRepository;
import com.polyreader.domain.repository.UserFavoriteTraderRepository;
import com.polyreader.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Use case de gerenciamento dos traders favoritos do usuário.
 */
@Service
public class ManageFavoritesUseCase {

    private final UserFavoriteTraderRepository favoritesRepository;
    private final UserRepository userRepository;
    private final TraderRepository traderRepository;

    public ManageFavoritesUseCase(UserFavoriteTraderRepository favoritesRepository,
                                  UserRepository userRepository,
                                  TraderRepository traderRepository) {
        this.favoritesRepository = favoritesRepository;
        this.userRepository = userRepository;
        this.traderRepository = traderRepository;
    }

    /** GET /favorites — lista traders favoritos do usuário. */
    public List<TraderResponse> listFavorites(String userId) {
        return favoritesRepository.findByUserId(UUID.fromString(userId))
                .stream()
                .map(fav -> toTraderResponse(fav.getTrader()))
                .toList();
    }

    /** POST /favorites/{wallet} — adiciona trader aos favoritos. */
    @Transactional
    public void addFavorite(String userId, String walletAddress) {
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Trader trader = traderRepository.findByWalletAddress(walletAddress.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Trader", walletAddress));

        if (!favoritesRepository.existsByUserIdAndTraderWalletAddress(
                user.getId(), trader.getWalletAddress())) {
            favoritesRepository.save(UserFavoriteTrader.create(user, trader));
        }
    }

    /** DELETE /favorites/{wallet} — remove trader dos favoritos. */
    @Transactional
    public void removeFavorite(String userId, String walletAddress) {
        favoritesRepository.findByUserIdAndTraderWalletAddress(
                        UUID.fromString(userId), walletAddress.toLowerCase())
                .ifPresent(favoritesRepository::delete);
    }

    private TraderResponse toTraderResponse(Trader t) {
        return new TraderResponse(t.getId(), t.getWalletAddress(), t.getDisplayName(),
                t.getTotalProfit(), t.getRealRoi(), t.getTotalVolume(),
                t.getTotalTrades(), t.getLastSyncedAt());
    }
}

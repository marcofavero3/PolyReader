package com.polyreader.application.usecase;

import com.polyreader.application.dto.response.MarketResponse;
import com.polyreader.application.dto.response.PageResponse;
import com.polyreader.application.dto.response.TraderPositionResponse;
import com.polyreader.application.dto.response.TraderResponse;
import com.polyreader.application.dto.response.TraderWithPositionsResponse;
import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.TraderPosition;
import com.polyreader.domain.exception.ResourceNotFoundException;
import com.polyreader.domain.repository.TraderPositionRepository;
import com.polyreader.domain.repository.TraderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case de consulta de traders e suas posições.
 */
@Service
public class GetTradersUseCase {

    private final TraderRepository traderRepository;
    private final TraderPositionRepository positionRepository;

    public GetTradersUseCase(TraderRepository traderRepository,
                             TraderPositionRepository positionRepository) {
        this.traderRepository = traderRepository;
        this.positionRepository = positionRepository;
    }

    /**
     * GET /traders?limit=50
     * Retorna lista flat de traders ordenados por ROI.
     */
    public List<TraderResponse> listTopTraders(int limit) {
        return traderRepository.findTopByRoi(limit)
                .stream().map(GetTradersUseCase::toTraderResponse).toList();
    }

    /**
     * GET /traders/{wallet}
     * Detalhe de um trader.
     */
    public TraderResponse getByWallet(String walletAddress) {
        return traderRepository.findByWalletAddress(walletAddress.toLowerCase())
                .map(GetTradersUseCase::toTraderResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Trader", walletAddress));
    }

    /**
     * GET /traders/{wallet}/positions
     * Retorna { trader, positions[] } — estrutura esperada pelo frontend.
     */
    public TraderWithPositionsResponse getWithPositions(String walletAddress) {
        Trader trader = traderRepository.findByWalletAddress(walletAddress.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Trader", walletAddress));

        List<TraderPositionResponse> positions =
                positionRepository.findOpenByTraderWalletAddress(walletAddress.toLowerCase())
                        .stream().map(GetTradersUseCase::toPositionResponse).toList();

        return new TraderWithPositionsResponse(toTraderResponse(trader), positions);
    }

    // ── Mappers ──────────────────────────────────────────────────────────────

    public static TraderResponse toTraderResponse(Trader t) {
        return new TraderResponse(
                t.getId(), t.getWalletAddress(), t.getDisplayName(),
                t.getTotalProfit(), t.getRealRoi(), t.getTotalVolume(),
                t.getTotalTrades(), t.getLastSyncedAt()
        );
    }

    public static MarketResponse toMarketResponse(Market m) {
        return new MarketResponse(
                m.getId(),
                m.getPolymarketConditionId(),
                m.getQuestion(),
                m.getCategory(),
                m.getCurrentPriceYes(),
                m.getCurrentPriceNo(),
                m.getVolume24h(),
                m.getTotalLiquidity(),
                m.getSpread(),
                m.getEndDate(),
                m.isActive(),
                m.isResolved()
        );
    }

    public static TraderPositionResponse toPositionResponse(TraderPosition p) {
        return new TraderPositionResponse(
                p.getId(),
                p.getSide(),
                p.getEntryPrice(),
                p.getCurrentPrice(),
                p.getInvestedAmount(),
                p.getCurrentProfit(),
                p.getCurrentRoi(),
                p.getConfidenceLevel(),
                p.isOpen(),
                p.getCreatedAt(),
                toMarketResponse(p.getMarket())
        );
    }
}

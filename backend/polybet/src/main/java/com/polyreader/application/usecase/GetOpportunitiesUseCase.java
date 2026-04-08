package com.polyreader.application.usecase;

import com.polyreader.application.dto.response.BetOpportunityResponse;
import com.polyreader.application.dto.response.PageResponse;
import com.polyreader.application.dto.response.TraderResponse;
import com.polyreader.domain.entity.BetOpportunity;
import com.polyreader.domain.repository.BetOpportunityRepository;
import com.polyreader.domain.repository.TraderPositionRepository;
import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.Side;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Use case de consulta das melhores oportunidades de aposta.
 * Retorna PageResponse e BetOpportunityResponse com market e topTraders embutidos,
 * conforme esperado pelo frontend Angular.
 */
@Service
public class GetOpportunitiesUseCase {

    private static final BigDecimal DEFAULT_MIN_SCORE = BigDecimal.valueOf(40);

    private final BetOpportunityRepository opportunityRepository;
    private final TraderPositionRepository positionRepository;

    public GetOpportunitiesUseCase(BetOpportunityRepository opportunityRepository,
                                   TraderPositionRepository positionRepository) {
        this.opportunityRepository = opportunityRepository;
        this.positionRepository = positionRepository;
    }

    /**
     * GET /opportunities/best
     * Retorna PageResponse<BetOpportunityResponse> com market e topTraders embutidos.
     */
    @Cacheable(value = "opportunities",
               key = "T(java.util.Objects).toString(#category) + ':' + " +
                     "T(java.util.Objects).toString(#side) + ':' + " +
                     "T(java.util.Objects).toString(#minScore) + ':' + #page + ':' + #size")
    public PageResponse<BetOpportunityResponse> getBest(MarketCategory category,
                                                         BigDecimal minScore,
                                                         Side side,
                                                         BigDecimal minVolume,
                                                         int page,
                                                         int size) {
        BigDecimal effectiveMinScore = minScore != null ? minScore : DEFAULT_MIN_SCORE;
        int effectiveSize = Math.min(size, 50);

        List<BetOpportunity> opportunities = opportunityRepository
                .findBest(category, effectiveMinScore, side, minVolume, page, effectiveSize);

        List<BetOpportunityResponse> content = opportunities.stream()
                .map(this::toResponse)
                .toList();

        // O repositório não retorna o total real de registros filtrados,
        // estimamos como page * size + content.size() para navegação correta
        long totalElements = (long) page * effectiveSize + content.size() +
                (content.size() == effectiveSize ? effectiveSize : 0);

        return PageResponse.of(content, page, effectiveSize, totalElements);
    }

    private BetOpportunityResponse toResponse(BetOpportunity b) {
        // Busca os top traders posicionados no mesmo lado do mercado
        List<TraderResponse> topTraders = positionRepository
                .findOpenByMarketConditionId(b.getMarket().getPolymarketConditionId())
                .stream()
                .filter(p -> p.getSide() == b.getSide())
                .map(p -> GetTradersUseCase.toTraderResponse(p.getTrader()))
                .limit(3)
                .toList();

        return new BetOpportunityResponse(
                b.getId(),
                b.getSide(),
                b.getOverallScore(),
                b.getSmartMoneyRatio(),
                b.getReasoning(),
                b.getGeneratedAt(),
                new BetOpportunityResponse.ScoreBreakdown(
                        b.getVolumeScore(), b.getLiquidityScore(),
                        b.getSpreadScore(), b.getTraderScore(), b.getTrendScore()
                ),
                GetMarketsUseCase.toResponse(b.getMarket()),
                topTraders
        );
    }
}

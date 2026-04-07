package com.polyreader.application.usecase;

import com.polyreader.application.dto.response.MarketResponse;
import com.polyreader.application.dto.response.PageResponse;
import com.polyreader.domain.entity.Market;
import com.polyreader.domain.exception.ResourceNotFoundException;
import com.polyreader.domain.repository.MarketRepository;
import com.polyreader.domain.valueobject.MarketCategory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case de consulta de mercados.
 * Retorna PageResponse para compatibilidade com o frontend.
 */
@Service
public class GetMarketsUseCase {

    private final MarketRepository marketRepository;

    public GetMarketsUseCase(MarketRepository marketRepository) {
        this.marketRepository = marketRepository;
    }

    /**
     * GET /markets?category=CRYPTO&page=0&size=20
     * Retorna PageResponse paginado conforme esperado pelo frontend.
     */
    @Cacheable(value = "markets",
               key = "(#category == null ? 'all' : #category.name()) + ':' + #page + ':' + #size")
    public PageResponse<MarketResponse> listActive(MarketCategory category, int page, int size) {
        List<Market> all = category != null
                ? marketRepository.findActiveByCategory(category)
                : marketRepository.findAllActive();

        // Paginação manual (dados já em memória — lista sempre razoável)
        int fromIndex = Math.min(page * size, all.size());
        int toIndex   = Math.min(fromIndex + size, all.size());
        List<MarketResponse> content = all.subList(fromIndex, toIndex)
                .stream().map(GetMarketsUseCase::toResponse).toList();

        return PageResponse.of(content, page, size, all.size());
    }

    /**
     * GET /markets/{conditionId}
     * Detalhe de um mercado.
     */
    @Cacheable(value = "market", key = "#conditionId")
    public MarketResponse getByConditionId(String conditionId) {
        return marketRepository.findByPolymarketConditionId(conditionId)
                .map(GetMarketsUseCase::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Market", conditionId));
    }

    /**
     * GET /markets/top?limit=20
     * Top mercados por volume (retorna lista plana).
     */
    @Cacheable(value = "markets-top", key = "#limit")
    public List<MarketResponse> getTopByVolume(int limit) {
        return marketRepository.findTopByVolume24h(limit)
                .stream().map(GetMarketsUseCase::toResponse).toList();
    }

    public static MarketResponse toResponse(Market m) {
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
}

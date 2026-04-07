package com.polyreader.domain.repository;

import com.polyreader.domain.entity.BetOpportunity;
import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.Side;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Port de repositório para {@link BetOpportunity}.
 */
public interface BetOpportunityRepository {

    BetOpportunity save(BetOpportunity opportunity);

    List<BetOpportunity> saveAll(List<BetOpportunity> opportunities);

    /**
     * Busca as melhores oportunidades com filtros.
     * Usado pelo endpoint /api/v1/opportunities/best.
     */
    List<BetOpportunity> findBest(MarketCategory category,
                                  BigDecimal minScore,
                                  Side side,
                                  BigDecimal minVolume,
                                  int page,
                                  int size);

    /**
     * Remove oportunidades antigas, mantendo apenas as N mais recentes.
     * Chamado após cada recálculo para controlar o crescimento da tabela.
     */
    void deleteOldKeepingLatest(int keepCount);

    long count(UUID id);
}

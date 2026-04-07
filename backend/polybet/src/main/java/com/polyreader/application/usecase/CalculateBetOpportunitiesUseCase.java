package com.polyreader.application.usecase;

import com.polyreader.domain.entity.BetOpportunity;
import com.polyreader.domain.entity.Market;
import com.polyreader.domain.repository.BetOpportunityRepository;
import com.polyreader.domain.repository.MarketRepository;
import com.polyreader.domain.valueobject.Side;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Orquestra o recálculo completo das oportunidades de aposta.
 *
 * <p><b>Fluxo:</b>
 * <ol>
 *   <li>Busca todos os mercados ativos</li>
 *   <li>Para cada mercado, calcula score para YES e NO</li>
 *   <li>Filtra apenas oportunidades com score ≥ 40 (evita ruído)</li>
 *   <li>Salva todas em batch</li>
 *   <li>Remove as mais antigas, mantendo máximo de 500 registros</li>
 * </ol>
 *
 * <p>O cálculo de YES e NO é independente — um mercado pode ter
 * oportunidade em ambos os lados ao mesmo tempo (ex: mercado volátil).
 */
@Service
public class CalculateBetOpportunitiesUseCase {

    private static final Logger log = LoggerFactory.getLogger(CalculateBetOpportunitiesUseCase.class);
    private static final double MIN_SCORE_THRESHOLD = 40.0;
    private static final int MAX_STORED_OPPORTUNITIES = 500;

    private final MarketRepository marketRepository;
    private final BetOpportunityRepository opportunityRepository;
    private final BetScoringService scoringService;

    public CalculateBetOpportunitiesUseCase(MarketRepository marketRepository,
                                            BetOpportunityRepository opportunityRepository,
                                            BetScoringService scoringService) {
        this.marketRepository = marketRepository;
        this.opportunityRepository = opportunityRepository;
        this.scoringService = scoringService;
    }

    @Transactional
    public void execute() {
        List<Market> activeMarkets = marketRepository.findAllActive();
        log.info("Calculando oportunidades para {} mercados ativos", activeMarkets.size());

        List<BetOpportunity> opportunities = new ArrayList<>();

        for (Market market : activeMarkets) {
            try {
                BetOpportunity yes = scoringService.score(market, Side.YES);
                if (yes.getOverallScore().doubleValue() >= MIN_SCORE_THRESHOLD) {
                    opportunities.add(yes);
                }

                BetOpportunity no = scoringService.score(market, Side.NO);
                if (no.getOverallScore().doubleValue() >= MIN_SCORE_THRESHOLD) {
                    opportunities.add(no);
                }
            } catch (Exception e) {
                log.warn("Falha ao calcular score do mercado {}: {}",
                        market.getPolymarketConditionId(), e.getMessage());
            }
        }

        if (!opportunities.isEmpty()) {
            opportunityRepository.saveAll(opportunities);
            opportunityRepository.deleteOldKeepingLatest(MAX_STORED_OPPORTUNITIES);
        }

        log.info("{} oportunidades calculadas e salvas (threshold ≥ {})",
                opportunities.size(), MIN_SCORE_THRESHOLD);
    }
}

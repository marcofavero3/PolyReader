package com.polyreader.application.usecase;

import com.polyreader.domain.entity.BetOpportunity;
import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.MarketPriceSnapshot;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.TraderPosition;
import com.polyreader.domain.repository.MarketPriceSnapshotRepository;
import com.polyreader.domain.repository.TraderPositionRepository;
import com.polyreader.domain.repository.TraderRepository;
import com.polyreader.domain.valueobject.Side;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Motor de análise central — calcula o score de uma oportunidade de aposta.
 *
 * <p><b>Por que na camada application?</b>
 * O BetScoringService orquestra múltiplos repositórios do domínio para produzir
 * uma {@link BetOpportunity}. Não é lógica pura de entidade (seria em {@code domain})
 * nem acesso a API externa (seria em {@code infrastructure}). É orquestração
 * de regras de negócio usando múltiplos agregados — pertence à {@code application}.
 *
 * <p><b>Critérios e pesos (configuráveis via application.yml):</b>
 * <pre>
 * VolumeScore    × 0.25 (padrão)
 * LiquidityScore × 0.20
 * SpreadScore    × 0.20
 * SmartMoneyScore× 0.25
 * TrendScore     × 0.10
 * </pre>
 */
@Service
public class BetScoringService {

    private static final Logger log = LoggerFactory.getLogger(BetScoringService.class);

    // Pesos configuráveis via application.yml
    @Value("${scoring.weights.volume:0.25}")
    private double weightVolume;

    @Value("${scoring.weights.liquidity:0.20}")
    private double weightLiquidity;

    @Value("${scoring.weights.spread:0.20}")
    private double weightSpread;

    @Value("${scoring.weights.smart-money:0.25}")
    private double weightSmartMoney;

    @Value("${scoring.weights.trend:0.10}")
    private double weightTrend;

    // Top N traders considerados "smart money"
    private static final int TOP_TRADERS_COUNT = 50;
    // Janela de tendência: 6 horas atrás
    private static final int TREND_HOURS = 6;

    private final TraderRepository traderRepository;
    private final TraderPositionRepository positionRepository;
    private final MarketPriceSnapshotRepository snapshotRepository;

    public BetScoringService(TraderRepository traderRepository,
                             TraderPositionRepository positionRepository,
                             MarketPriceSnapshotRepository snapshotRepository) {
        this.traderRepository = traderRepository;
        this.positionRepository = positionRepository;
        this.snapshotRepository = snapshotRepository;
    }

    /**
     * Calcula uma {@link BetOpportunity} para um lado (YES/NO) de um mercado.
     *
     * @param market  mercado a analisar
     * @param side    lado da aposta (YES ou NO)
     * @return oportunidade calculada com breakdown de scores
     */
    public BetOpportunity score(Market market, Side side) {
        BigDecimal volumeScore = calculateVolumeScore(market.getVolume24h());
        BigDecimal liquidityScore = calculateLiquidityScore(market.getTotalLiquidity());
        BigDecimal spreadScore = calculateSpreadScore(market.getSpread());
        SmartMoneyResult smartMoney = calculateSmartMoneyScore(market, side);
        BigDecimal trendScore = calculateTrendScore(market, side);

        BigDecimal overallScore = calculateWeightedScore(
                volumeScore, liquidityScore, spreadScore,
                smartMoney.score(), trendScore
        );

        String reasoning = generateReasoning(
                market, side, overallScore, volumeScore, liquidityScore,
                spreadScore, smartMoney, trendScore
        );

        return BetOpportunity.create(
                market, side, overallScore,
                volumeScore, liquidityScore, spreadScore,
                smartMoney.score(), trendScore,
                smartMoney.ratio(), reasoning
        );
    }

    // ── Critério 1: VolumeScore ───────────────────────────────────────────────

    /**
     * Volume 24h:
     * > $500k  → 100
     * $100-500k→ 60-99 (proporcional)
     * $10-100k → 20-59 (proporcional)
     * < $10k   → 0-19
     */
    BigDecimal calculateVolumeScore(BigDecimal volume24h) {
        if (volume24h == null) return BigDecimal.ZERO;
        double v = volume24h.doubleValue();

        double score;
        if (v >= 500_000) {
            score = 100.0;
        } else if (v >= 100_000) {
            score = 60.0 + (v - 100_000) / (500_000 - 100_000) * 39.0;
        } else if (v >= 10_000) {
            score = 20.0 + (v - 10_000) / (100_000 - 10_000) * 39.0;
        } else {
            score = v / 10_000 * 19.0;
        }

        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }

    // ── Critério 2: LiquidityScore ────────────────────────────────────────────

    /**
     * Liquidez total:
     * > $1M → 100
     * Escala logarítmica abaixo disso para não penalizar excessivamente.
     */
    BigDecimal calculateLiquidityScore(BigDecimal totalLiquidity) {
        if (totalLiquidity == null) return BigDecimal.ZERO;
        double liq = totalLiquidity.doubleValue();

        double score;
        if (liq >= 1_000_000) {
            score = 100.0;
        } else if (liq >= 100_000) {
            score = 60.0 + (liq - 100_000) / (1_000_000 - 100_000) * 40.0;
        } else if (liq >= 10_000) {
            score = 20.0 + (liq - 10_000) / (100_000 - 10_000) * 40.0;
        } else {
            score = liq / 10_000 * 20.0;
        }

        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }

    // ── Critério 3: SpreadScore ───────────────────────────────────────────────

    /**
     * Spread (bid-ask):
     * < 1%   → 100
     * 1-3%   → 60-99
     * 3-5%   → 20-59
     * > 5%   → 0-19
     */
    BigDecimal calculateSpreadScore(BigDecimal spread) {
        if (spread == null) return BigDecimal.valueOf(50); // neutro se desconhecido
        double s = spread.doubleValue();

        double score;
        if (s < 0.01) {
            score = 100.0;
        } else if (s < 0.03) {
            score = 99.0 - (s - 0.01) / (0.03 - 0.01) * 39.0;
        } else if (s < 0.05) {
            score = 59.0 - (s - 0.03) / (0.05 - 0.03) * 39.0;
        } else {
            score = Math.max(0, 19.0 - (s - 0.05) * 100);
        }

        return BigDecimal.valueOf(Math.max(0, score)).setScale(2, RoundingMode.HALF_UP);
    }

    // ── Critério 4: SmartMoneyScore ───────────────────────────────────────────

    /**
     * Analisa quantos dos top-50 traders por ROI estão posicionados
     * no mesmo lado do mercado.
     *
     * <p>Peso de cada trader = proporcional ao seu ROI.
     * Bônus se ConfidenceLevel = HIGH (investimento > 2x a média).
     */
    SmartMoneyResult calculateSmartMoneyScore(Market market, Side side) {
        List<Trader> topTraders = traderRepository.findTopByRoi(TOP_TRADERS_COUNT);
        if (topTraders.isEmpty()) return new SmartMoneyResult(BigDecimal.valueOf(50), BigDecimal.ZERO);

        List<TraderPosition> positions = positionRepository
                .findOpenByMarketConditionId(market.getPolymarketConditionId());

        // Filtra posições do lado correto e que sejam de top traders
        List<TraderPosition> alignedPositions = positions.stream()
                .filter(p -> p.getSide() == side)
                .filter(p -> topTraders.stream()
                        .anyMatch(t -> t.getWalletAddress().equals(p.getTrader().getWalletAddress())))
                .toList();

        if (alignedPositions.isEmpty()) {
            return new SmartMoneyResult(BigDecimal.valueOf(30), BigDecimal.ZERO);
        }

        double ratio = (double) alignedPositions.size() / topTraders.size();

        // Score baseado no ROI ponderado dos traders alinhados
        double weightedScore = 0;
        double totalWeight = 0;

        for (TraderPosition position : alignedPositions) {
            Trader trader = position.getTrader();
            double roiWeight = Math.max(0, trader.getRealRoi().doubleValue());
            // Bônus de 20% para posições HIGH confidence
            double confidenceMultiplier = switch (position.getConfidenceLevel()) {
                case HIGH -> 1.2;
                case MEDIUM -> 1.0;
                case LOW -> 0.8;
            };
            weightedScore += roiWeight * confidenceMultiplier;
            totalWeight += roiWeight;
        }

        double rawScore = totalWeight > 0 ? (weightedScore / totalWeight) * 100 : 50;
        // Ajusta pelo ratio de traders posicionados
        double finalScore = rawScore * (0.5 + ratio * 0.5);
        finalScore = Math.min(100, finalScore);

        return new SmartMoneyResult(
                BigDecimal.valueOf(finalScore).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(ratio).setScale(4, RoundingMode.HALF_UP)
        );
    }

    // ── Critério 5: TrendScore ────────────────────────────────────────────────

    /**
     * Compara preço atual com snapshot de 6h atrás:
     * Crescimento > 5%  → 80-100
     * Estável           → 40-60
     * Queda             → 0-39
     */
    BigDecimal calculateTrendScore(Market market, Side side) {
        Instant sixHoursAgo = Instant.now().minus(TREND_HOURS, ChronoUnit.HOURS);
        Optional<MarketPriceSnapshot> snapshotOpt = snapshotRepository
                .findClosestToTime(market.getPolymarketConditionId(), sixHoursAgo);

        if (snapshotOpt.isEmpty()) {
            return BigDecimal.valueOf(50); // neutro — sem dados históricos
        }

        MarketPriceSnapshot snapshot = snapshotOpt.get();
        BigDecimal currentPrice = side == Side.YES
                ? market.getCurrentPriceYes() : market.getCurrentPriceNo();
        BigDecimal pastPrice = side == Side.YES
                ? snapshot.getPriceYes() : snapshot.getPriceNo();

        if (pastPrice.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.valueOf(50);

        double change = (currentPrice.doubleValue() - pastPrice.doubleValue()) / pastPrice.doubleValue();

        double score;
        if (change > 0.05) {
            // Crescimento forte → 80-100
            score = 80.0 + Math.min(20.0, change * 200);
        } else if (change > 0.02) {
            // Crescimento moderado → 60-80
            score = 60.0 + (change - 0.02) / 0.03 * 20.0;
        } else if (change > -0.02) {
            // Estável → 40-60
            score = 50.0 + change * 500; // centralizado em 50
        } else if (change > -0.05) {
            // Queda moderada → 20-39
            score = 39.0 + (change + 0.02) / 0.03 * 19.0;
        } else {
            // Queda forte → 0-19
            score = Math.max(0, 19.0 + (change + 0.05) * 200);
        }

        return BigDecimal.valueOf(Math.min(100, Math.max(0, score))).setScale(2, RoundingMode.HALF_UP);
    }

    // ── Score final ponderado ─────────────────────────────────────────────────

    private BigDecimal calculateWeightedScore(BigDecimal volume, BigDecimal liquidity,
                                               BigDecimal spread, BigDecimal smartMoney,
                                               BigDecimal trend) {
        double weighted = volume.doubleValue() * weightVolume
                + liquidity.doubleValue() * weightLiquidity
                + spread.doubleValue() * weightSpread
                + smartMoney.doubleValue() * weightSmartMoney
                + trend.doubleValue() * weightTrend;

        return BigDecimal.valueOf(Math.min(100, Math.max(0, weighted)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ── Geração de reasoning textual ─────────────────────────────────────────

    private String generateReasoning(Market market, Side side, BigDecimal overall,
                                      BigDecimal volume, BigDecimal liquidity,
                                      BigDecimal spread, SmartMoneyResult smartMoney,
                                      BigDecimal trend) {
        StringBuilder sb = new StringBuilder();
        BigDecimal currentPrice = side == Side.YES
                ? market.getCurrentPriceYes() : market.getCurrentPriceNo();

        sb.append(String.format("Mercado \"%s\" — %s @ %.0f%%",
                truncate(market.getQuestion(), 60), side.name(),
                currentPrice.doubleValue() * 100));

        // Destaque do critério mais forte
        if (overall.doubleValue() >= 75) {
            sb.append(". ✅ Oportunidade de ALTO score");
        } else if (overall.doubleValue() >= 55) {
            sb.append(". 🟡 Oportunidade de score MODERADO");
        } else {
            sb.append(". ⚠️ Score BAIXO — cautela recomendada");
        }

        if (smartMoney.ratio().doubleValue() > 0.1) {
            sb.append(String.format(". %.0f%% dos top traders estão posicionados nesse lado",
                    smartMoney.ratio().doubleValue() * 100));
        }
        if (volume.doubleValue() > 70) {
            sb.append(String.format(". Alto volume de negociação ($%.0fk/24h)",
                    market.getVolume24h().doubleValue() / 1000));
        }
        if (spread.doubleValue() > 70) {
            sb.append(". Spread estreito indica boa liquidez");
        }
        if (trend.doubleValue() > 75) {
            sb.append(". Tendência de preço crescente nas últimas 6h");
        } else if (trend.doubleValue() < 30) {
            sb.append(". Tendência de queda de preço — risco maior");
        }

        return sb.toString();
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }

    /**
     * Resultado do cálculo SmartMoney: score e ratio de traders alinhados.
     */
    public record SmartMoneyResult(BigDecimal score, BigDecimal ratio) {}
}

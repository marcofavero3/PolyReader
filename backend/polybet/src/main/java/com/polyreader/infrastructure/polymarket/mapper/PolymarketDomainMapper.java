package com.polyreader.infrastructure.polymarket.mapper;

import com.polyreader.domain.entity.Market;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.TraderPosition;
import com.polyreader.domain.valueobject.ConfidenceLevel;
import com.polyreader.domain.valueobject.MarketCategory;
import com.polyreader.domain.valueobject.Side;
import com.polyreader.infrastructure.polymarket.client.DataLeaderboardEntryDto;
import com.polyreader.infrastructure.polymarket.client.DataPositionDto;
import com.polyreader.infrastructure.polymarket.client.GammaMarketDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Mapper da API Polymarket → entidades de domínio.
 *
 * <p><b>Por que não usar MapStruct aqui?</b>
 * O mapeamento da API externa envolve lógica não-trivial:
 * <ul>
 *   <li>Parse de strings como {@code "0.73"} para BigDecimal</li>
 *   <li>Mapeamento de tags para {@code MarketCategory} com fallback para OTHER</li>
 *   <li>Parsing de datas ISO 8601 com tratamento de formatos variados</li>
 *   <li>Validação de nulos em campos opcionais da API</li>
 * </ul>
 * MapStruct brilha em mapeamentos simples 1:1. Para transformações com lógica,
 * um mapper manual é mais legível e testável.
 *
 * <p>Este componente é puro: sem estado, sem efeitos colaterais.
 * É seguro usá-lo em contextos concorrentes (jobs paralelos).
 */
@Component
public class PolymarketDomainMapper {

    private static final Logger log = LoggerFactory.getLogger(PolymarketDomainMapper.class);
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal HALF = new BigDecimal("0.5");

    // ── Gamma API → Market ────────────────────────────────────────────────────

    /**
     * Converte um DTO da Gamma API para a entidade de domínio Market.
     * Retorna null se o DTO não tiver dados mínimos válidos.
     */
    public Market toMarket(GammaMarketDto dto) {
        if (dto == null || dto.conditionId() == null || dto.question() == null) {
            log.warn("DTO de mercado inválido recebido da Gamma API — ignorando");
            return null;
        }

        BigDecimal priceYes = extractPriceYes(dto);
        BigDecimal priceNo = extractPriceNo(dto);
        BigDecimal volume = dto.volume24hr() != null ? dto.volume24hr() : ZERO;
        BigDecimal liquidity = dto.liquidityNum() != null ? dto.liquidityNum() : ZERO;
        BigDecimal spread = dto.spread() != null ? dto.spread() : ZERO;
        MarketCategory category = mapCategory(dto.tags());
        Instant endDate = parseEndDate(dto.endDateIso());

        return Market.create(
                dto.conditionId(),
                dto.question(),
                category,
                priceYes,
                priceNo,
                volume,
                liquidity,
                spread,
                endDate
        );
    }

    /**
     * Converte lista de DTOs da Gamma API para entidades de domínio.
     * DTOs inválidos são silenciosamente ignorados (logged em WARN).
     */
    public List<Market> toMarkets(List<GammaMarketDto> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream()
                .map(this::toMarket)
                .filter(m -> m != null)
                .toList();
    }

    // ── Data API → Trader ─────────────────────────────────────────────────────

    /**
     * Converte um entry do leaderboard para a entidade de domínio Trader.
     */
    public Trader toTrader(DataLeaderboardEntryDto dto) {
        if (dto == null) return null;

        String walletAddress = dto.getEffectiveWalletAddress();
        if (walletAddress == null || walletAddress.isBlank()) {
            log.warn("Entry do leaderboard sem wallet address — ignorando");
            return null;
        }

        String displayName = dto.name() != null ? dto.name()
                : walletAddress.substring(0, Math.min(8, walletAddress.length())) + "...";

        return Trader.create(
                walletAddress.toLowerCase(), // Normalizar para minúsculas
                displayName,
                dto.pnl() != null ? dto.pnl() : ZERO,
                dto.roi() != null ? dto.roi() : ZERO,
                dto.volume() != null ? dto.volume() : ZERO,
                dto.tradesCount() != null ? dto.tradesCount() : 0
        );
    }

    /**
     * Converte lista de entries do leaderboard para traders do domínio.
     */
    public List<Trader> toTraders(List<DataLeaderboardEntryDto> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream()
                .map(this::toTrader)
                .filter(t -> t != null)
                .toList();
    }

    // ── Data API → TraderPosition ─────────────────────────────────────────────

    /**
     * Converte um DTO de posição para a entidade de domínio TraderPosition.
     *
     * @param dto                DTO da posição
     * @param trader             trader dono da posição
     * @param market             mercado da posição
     * @param traderAvgInvested  média histórica de investimento do trader
     */
    public TraderPosition toTraderPosition(DataPositionDto dto,
                                           Trader trader,
                                           Market market,
                                           BigDecimal traderAvgInvested) {
        if (dto == null || trader == null || market == null) return null;

        Side side = parseSide(dto.outcome());
        BigDecimal entryPrice = dto.avgPrice() != null ? dto.avgPrice() : HALF;
        BigDecimal currentPrice = dto.curPrice() != null ? dto.curPrice() : entryPrice;
        BigDecimal invested = dto.size() != null ? dto.size() : ZERO;
        BigDecimal profit = dto.pnl() != null ? dto.pnl() : ZERO;
        BigDecimal roi = dto.roi() != null ? dto.roi() : ZERO;

        return TraderPosition.create(
                trader,
                market,
                side,
                entryPrice,
                currentPrice,
                invested,
                profit,
                roi,
                traderAvgInvested
        );
    }

    // ── Helpers privados ──────────────────────────────────────────────────────

    /**
     * Extrai o preço YES do DTO.
     * OutcomePrices é um array de strings: ["0.73", "0.27"]
     */
    private BigDecimal extractPriceYes(GammaMarketDto dto) {
        if (dto.outcomePrices() != null && !dto.outcomePrices().isEmpty()) {
            try {
                return new BigDecimal(dto.outcomePrices().get(0));
            } catch (NumberFormatException e) {
                log.debug("Falha ao parsear outcomePrices[0]: {}", dto.outcomePrices().get(0));
            }
        }
        // Fallback: busca nos tokens
        if (dto.tokens() != null) {
            return dto.tokens().stream()
                    .filter(t -> "Yes".equalsIgnoreCase(t.outcome()) && t.price() != null)
                    .map(GammaMarketDto.TokenDto::price)
                    .findFirst()
                    .orElse(HALF);
        }
        return HALF;
    }

    private BigDecimal extractPriceNo(GammaMarketDto dto) {
        if (dto.outcomePrices() != null && dto.outcomePrices().size() > 1) {
            try {
                return new BigDecimal(dto.outcomePrices().get(1));
            } catch (NumberFormatException e) {
                log.debug("Falha ao parsear outcomePrices[1]: {}", dto.outcomePrices().get(1));
            }
        }
        if (dto.tokens() != null) {
            return dto.tokens().stream()
                    .filter(t -> "No".equalsIgnoreCase(t.outcome()) && t.price() != null)
                    .map(GammaMarketDto.TokenDto::price)
                    .findFirst()
                    .orElse(HALF);
        }
        return HALF;
    }

    /**
     * Mapeia tags da Gamma API para o enum MarketCategory.
     *
     * <p>A API retorna slugs como "us-politics", "crypto", "sports", etc.
     * Usamos contains() para ser resiliente a variações de nomenclatura.
     */
    private MarketCategory mapCategory(List<GammaMarketDto.TagDto> tags) {
        if (tags == null || tags.isEmpty()) return MarketCategory.OTHER;

        for (var tag : tags) {
            String slug = tag.slug() != null ? tag.slug().toLowerCase() : "";
            String label = tag.label() != null ? tag.label().toLowerCase() : "";

            if (slug.contains("politic") || label.contains("politic") ||
                    slug.contains("election") || label.contains("election") ||
                    slug.contains("president") || label.contains("president")) {
                return MarketCategory.POLITICS;
            }
            if (slug.contains("sport") || label.contains("sport") ||
                    slug.contains("nba") || slug.contains("nfl") ||
                    slug.contains("soccer") || slug.contains("football") ||
                    slug.contains("tennis") || slug.contains("baseball")) {
                return MarketCategory.SPORTS;
            }
            if (slug.contains("crypto") || label.contains("crypto") ||
                    slug.contains("bitcoin") || slug.contains("ethereum") ||
                    slug.contains("defi") || slug.contains("blockchain")) {
                return MarketCategory.CRYPTO;
            }
            if (slug.contains("econ") || label.contains("econ") ||
                    slug.contains("gdp") || slug.contains("inflation") ||
                    slug.contains("recession")) {
                return MarketCategory.ECONOMY;
            }
            if (slug.contains("tech") || label.contains("tech") ||
                    slug.contains("ai") || slug.contains("artificial-intelligence")) {
                return MarketCategory.TECH;
            }
            if (slug.contains("finance") || label.contains("finance") ||
                    slug.contains("stock") || slug.contains("market") ||
                    slug.contains("bank") || slug.contains("fed")) {
                return MarketCategory.FINANCE;
            }
            if (slug.contains("climate") || label.contains("climate") ||
                    slug.contains("weather") || slug.contains("energ")) {
                return MarketCategory.CLIMATE;
            }
            if (slug.contains("culture") || label.contains("culture") ||
                    slug.contains("entertain") || slug.contains("award") ||
                    slug.contains("oscar") || slug.contains("movie")) {
                return MarketCategory.CULTURE;
            }
        }

        return MarketCategory.OTHER;
    }

    /**
     * Parseia data ISO 8601 da Gamma API.
     * A API pode retornar formatos variados — tratamos com fallback para null.
     */
    private Instant parseEndDate(String endDateIso) {
        if (endDateIso == null || endDateIso.isBlank()) return null;
        try {
            return OffsetDateTime.parse(endDateIso).toInstant();
        } catch (DateTimeParseException e) {
            try {
                return Instant.parse(endDateIso);
            } catch (DateTimeParseException e2) {
                log.debug("Não foi possível parsear endDate: {}", endDateIso);
                return null;
            }
        }
    }

    /**
     * Converte o campo "outcome" da Data API para o enum Side.
     * A API retorna "YES", "NO", "Yes", "No" — normalizamos.
     */
    private Side parseSide(String outcome) {
        if (outcome == null) return Side.YES;
        return "NO".equalsIgnoreCase(outcome) ? Side.NO : Side.YES;
    }
}

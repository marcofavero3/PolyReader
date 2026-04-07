import { Trader, TraderDetail, MonthlyProfit } from '../../domain/models/trader.model';
import { TraderPosition } from '../../domain/models/trader-position.model';
import { Market, PageResponse } from '../../domain/models/market.model';
import { TraderDTO, TraderPositionDTO, MarketDTO, PageDTO } from '../dto/api.dto';

export class TraderMapper {
  static toDomain(dto: TraderDTO): Trader {
    return {
      walletAddress: dto.walletAddress,
      displayName:   dto.displayName,
      totalProfit:   dto.totalProfit,
      realRoi:       dto.realRoi,
      totalVolume:   dto.totalVolume,
      totalTrades:   dto.totalTrades,
      lastSyncedAt:  dto.lastSyncedAt,
      isFavorite:    false, // será enriquecido pelo TraderFacade
    };
  }

  static positionToDomain(dto: TraderPositionDTO): TraderPosition {
    return {
      id:              dto.id,
      side:            dto.side,
      entryPrice:      dto.entryPrice,
      currentPrice:    dto.currentPrice,
      investedAmount:  dto.investedAmount,
      currentProfit:   dto.currentProfit,
      currentRoi:      dto.currentRoi,
      confidenceLevel: dto.confidenceLevel,
      open:            dto.open,
      createdAt:       dto.createdAt,
      market:          TraderMapper.marketToDomain(dto.market),
    };
  }

  static marketToDomain(dto: MarketDTO): Market {
    return {
      polymarketConditionId: dto.polymarketConditionId,
      question:              dto.question,
      category:              dto.category,
      currentPriceYes:       dto.currentPriceYes,
      currentPriceNo:        dto.currentPriceNo,
      volume24h:             dto.volume24h,
      totalLiquidity:        dto.totalLiquidity,
      spread:                dto.spread,
      endDate:               dto.endDate,
      active:                dto.active,
      resolved:              dto.resolved,
      resolutionValue:       dto.resolutionValue,
    };
  }

  static toDetailDomain(
    dto: TraderDTO,
    positions: TraderPositionDTO[]
  ): TraderDetail {
    const open   = positions.filter(p => p.open).map(TraderMapper.positionToDomain);
    const closed = positions.filter(p => !p.open).map(TraderMapper.positionToDomain);

    const monthlyProfits = TraderMapper.buildMonthlyProfits(closed);

    return {
      ...TraderMapper.toDomain(dto),
      openPositions:   open,
      closedPositions: closed,
      monthlyProfits,
    };
  }

  /** Agrupa posições fechadas por mês para o gráfico de barras */
  private static buildMonthlyProfits(positions: TraderPosition[]): MonthlyProfit[] {
    const map = new Map<string, number>();

    for (const pos of positions) {
      const month = pos.createdAt.substring(0, 7); // 'YYYY-MM'
      map.set(month, (map.get(month) ?? 0) + pos.currentProfit);
    }

    return Array.from(map.entries())
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([month, profit]) => ({ month, profit }));
  }
}

export function mapPage<TDTO, TDomain>(
  dto: PageDTO<TDTO>,
  mapper: (item: TDTO) => TDomain
): PageResponse<TDomain> {
  return {
    content:       dto.content.map(mapper),
    totalElements: dto.totalElements,
    totalPages:    dto.totalPages,
    size:          dto.size,
    number:        dto.number,
  };
}

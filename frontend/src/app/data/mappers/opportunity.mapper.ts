import { BetOpportunity } from '../../domain/models/bet-opportunity.model';
import { BetOpportunityDTO } from '../dto/api.dto';
import { TraderMapper } from './trader.mapper';

export class OpportunityMapper {
  static toDomain(dto: BetOpportunityDTO): BetOpportunity {
    return {
      id:             dto.id,
      side:           dto.side,
      overallScore:   dto.overallScore,
      smartMoneyRatio: dto.smartMoneyRatio,
      reasoning:      dto.reasoning,
      generatedAt:    dto.generatedAt,
      scoreBreakdown: {
        volumeScore:    dto.scoreBreakdown.volumeScore,
        liquidityScore: dto.scoreBreakdown.liquidityScore,
        spreadScore:    dto.scoreBreakdown.spreadScore,
        traderScore:    dto.scoreBreakdown.traderScore,
        trendScore:     dto.scoreBreakdown.trendScore,
      },
      market:     TraderMapper.marketToDomain(dto.market),
      topTraders: dto.topTraders.map(TraderMapper.toDomain),
    };
  }
}

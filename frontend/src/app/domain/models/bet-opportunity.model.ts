import { Market } from './market.model';
import { Trader } from './trader.model';

export interface ScoreBreakdown {
  volumeScore: number;
  liquidityScore: number;
  spreadScore: number;
  traderScore: number;
  trendScore: number;
}

export interface BetOpportunity {
  id: string;
  market: Market;
  side: 'YES' | 'NO';
  overallScore: number;
  scoreBreakdown: ScoreBreakdown;
  smartMoneyRatio: number;
  topTraders: Trader[];
  reasoning: string;
  generatedAt: string;
}

export interface OpportunityFilters {
  minScore: number;
  category: string | null;
  side: 'YES' | 'NO' | 'ALL';
  minVolume: number | null;
  page: number;
  size: number;
}

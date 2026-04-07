import { Category } from '../../domain/enums/category.enum';
import { ConfidenceLevel } from '../../domain/enums/confidence.enum';

export interface TraderDTO {
  walletAddress: string;
  displayName:   string;
  totalProfit:   number;
  realRoi:       number;
  totalVolume:   number;
  totalTrades:   number;
  lastSyncedAt:  string;
}

export interface TraderPositionDTO {
  id:              string;
  side:            'YES' | 'NO';
  entryPrice:      number;
  currentPrice:    number;
  investedAmount:  number;
  currentProfit:   number;
  currentRoi:      number;
  confidenceLevel: ConfidenceLevel;
  open:            boolean;
  createdAt:       string;
  market: {
    polymarketConditionId: string;
    question:              string;
    category:              Category;
    currentPriceYes:       number;
    currentPriceNo:        number;
    volume24h:             number;
    totalLiquidity:        number;
    spread:                number;
    endDate:               string;
    active:                boolean;
    resolved:              boolean;
    resolutionValue?:      'YES' | 'NO';
  };
}

export interface MarketDTO {
  polymarketConditionId: string;
  question:              string;
  category:              Category;
  currentPriceYes:       number;
  currentPriceNo:        number;
  volume24h:             number;
  totalLiquidity:        number;
  spread:                number;
  endDate:               string;
  active:                boolean;
  resolved:              boolean;
  resolutionValue?:      'YES' | 'NO';
}

export interface BetOpportunityDTO {
  id:             string;
  side:           'YES' | 'NO';
  overallScore:   number;
  smartMoneyRatio: number;
  reasoning:      string;
  generatedAt:    string;
  scoreBreakdown: {
    volumeScore:    number;
    liquidityScore: number;
    spreadScore:    number;
    traderScore:    number;
    trendScore:     number;
  };
  market:      MarketDTO;
  topTraders:  TraderDTO[];
}

export interface PageDTO<T> {
  content:       T[];
  totalElements: number;
  totalPages:    number;
  size:          number;
  number:        number;
}

export interface FavoriteDTO {
  walletAddress: string;
  displayName:   string;
  positions:     TraderPositionDTO[];
}

import { Market } from './market.model';
import { ConfidenceLevel } from '../enums/confidence.enum';

export interface TraderPosition {
  id: string;
  market: Market;
  side: 'YES' | 'NO';
  entryPrice: number;
  currentPrice: number;
  investedAmount: number;
  currentProfit: number;
  currentRoi: number;
  confidenceLevel: ConfidenceLevel;
  open: boolean;
  createdAt: string;
}

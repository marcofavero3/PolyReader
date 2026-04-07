import { TraderPosition } from './trader-position.model';

export interface MonthlyProfit {
  month: string; // ISO format: 'YYYY-MM'
  profit: number;
}

export interface Trader {
  walletAddress: string;
  displayName: string;
  totalProfit: number;
  realRoi: number;
  totalVolume: number;
  totalTrades: number;
  lastSyncedAt: string;
  isFavorite?: boolean; // enriquecido pelo frontend
}

export interface TraderDetail extends Trader {
  openPositions: TraderPosition[];
  closedPositions: TraderPosition[];
  monthlyProfits: MonthlyProfit[];
}

import { Category } from '../enums/category.enum';

export interface Market {
  polymarketConditionId: string;
  question: string;
  category: Category;
  currentPriceYes: number;
  currentPriceNo: number;
  volume24h: number;
  totalLiquidity: number;
  spread: number;
  endDate: string;
  active: boolean;
  resolved: boolean;
  resolutionValue?: 'YES' | 'NO';
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

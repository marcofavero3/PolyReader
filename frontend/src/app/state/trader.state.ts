import { Injectable, signal, computed } from '@angular/core';
import { Trader } from '../domain/models/trader.model';
import { Period } from '../domain/enums/period.enum';
import { Category } from '../domain/enums/category.enum';

export type LeaderboardSort = 'profit' | 'roi' | 'volume';

export interface LeaderboardFilters {
  period:   Period;
  sort:     LeaderboardSort;
  category: Category | null;
  limit:    number;
}

@Injectable({ providedIn: 'root' })
export class TraderState {
  private readonly _traders   = signal<Trader[]>([]);
  private readonly _isLoading = signal(false);
  private readonly _error     = signal<string | null>(null);
  private readonly _filters   = signal<LeaderboardFilters>({
    period:   'ALL_TIME',
    sort:     'profit',
    category: null,
    limit:    50,
  });

  readonly traders   = this._traders.asReadonly();
  readonly isLoading = this._isLoading.asReadonly();
  readonly error     = this._error.asReadonly();
  readonly filters   = this._filters.asReadonly();

  readonly hasTraders   = computed(() => this._traders().length > 0);
  readonly totalTraders = computed(() => this._traders().length);
  readonly favoriteCount = computed(() => this._traders().filter(t => t.isFavorite).length);

  setTraders(traders: Trader[]): void {
    this._traders.set(traders);
  }

  setLoading(loading: boolean): void {
    this._isLoading.set(loading);
  }

  setError(error: string | null): void {
    this._error.set(error);
  }

  updateFilters(partial: Partial<LeaderboardFilters>): void {
    this._filters.update(current => ({ ...current, ...partial }));
  }

  toggleFavoriteInList(walletAddress: string): void {
    this._traders.update(list =>
      list.map(t =>
        t.walletAddress === walletAddress
          ? { ...t, isFavorite: !t.isFavorite }
          : t
      )
    );
  }

  markFavorites(favoriteAddresses: Set<string>): void {
    this._traders.update(list =>
      list.map(t => ({ ...t, isFavorite: favoriteAddresses.has(t.walletAddress) }))
    );
  }
}

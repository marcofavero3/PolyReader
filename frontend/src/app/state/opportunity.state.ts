import { Injectable, signal, computed } from '@angular/core';
import { BetOpportunity, OpportunityFilters } from '../domain/models/bet-opportunity.model';

@Injectable({ providedIn: 'root' })
export class OpportunityState {
  private readonly _opportunities = signal<BetOpportunity[]>([]);
  private readonly _isLoading     = signal(false);
  private readonly _error         = signal<string | null>(null);
  private readonly _filters       = signal<OpportunityFilters>({
    minScore: 50,
    category: null,
    side:     'ALL',
    minVolume: null,
    page:     0,
    size:     20,
  });
  private readonly _totalElements = signal(0);
  private readonly _totalPages    = signal(0);

  readonly opportunities  = this._opportunities.asReadonly();
  readonly isLoading      = this._isLoading.asReadonly();
  readonly error          = this._error.asReadonly();
  readonly filters        = this._filters.asReadonly();
  readonly totalElements  = this._totalElements.asReadonly();
  readonly totalPages     = this._totalPages.asReadonly();

  readonly hasOpportunities = computed(() => this._opportunities().length > 0);
  readonly filteredCount    = computed(() => this._opportunities().length);
  readonly hasHighScore     = computed(() =>
    this._opportunities().some(o => o.overallScore >= 80)
  );

  setOpportunities(opportunities: BetOpportunity[]): void {
    this._opportunities.set(opportunities);
  }

  setLoading(loading: boolean): void {
    this._isLoading.set(loading);
  }

  setError(error: string | null): void {
    this._error.set(error);
  }

  updateFilters(partial: Partial<OpportunityFilters>): void {
    this._filters.update(current => ({ ...current, ...partial, page: 0 }));
  }

  setPage(page: number): void {
    this._filters.update(current => ({ ...current, page }));
  }

  setPagination(totalElements: number, totalPages: number): void {
    this._totalElements.set(totalElements);
    this._totalPages.set(totalPages);
  }
}

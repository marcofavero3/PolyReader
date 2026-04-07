import { Injectable, inject, signal, computed } from '@angular/core';
import { finalize } from 'rxjs';
import { MarketRepository, MarketFilters } from '../data/repositories/market.repository';
import { Market, PageResponse } from '../domain/models/market.model';
import { NotificationService } from '../core/services/notification.service';

@Injectable({ providedIn: 'root' })
export class MarketFacade {
  private readonly marketRepository   = inject(MarketRepository);
  private readonly notificationService = inject(NotificationService);

  private readonly _markets       = signal<Market[]>([]);
  private readonly _isLoading     = signal(false);
  private readonly _error         = signal<string | null>(null);
  private readonly _totalElements = signal(0);
  private readonly _totalPages    = signal(0);
  private readonly _currentPage   = signal(0);
  private readonly _filters       = signal<MarketFilters>({
    page: 0,
    size: 20,
  });

  readonly markets       = this._markets.asReadonly();
  readonly isLoading     = this._isLoading.asReadonly();
  readonly error         = this._error.asReadonly();
  readonly totalElements = this._totalElements.asReadonly();
  readonly totalPages    = this._totalPages.asReadonly();
  readonly currentPage   = this._currentPage.asReadonly();
  readonly filters       = this._filters.asReadonly();

  readonly hasMarkets    = computed(() => this._markets().length > 0);

  loadMarkets(): void {
    this._isLoading.set(true);
    this._error.set(null);

    this.marketRepository.getMarkets(this._filters()).pipe(
      finalize(() => this._isLoading.set(false))
    ).subscribe({
      next: page => {
        this._markets.set(page.content);
        this._totalElements.set(page.totalElements);
        this._totalPages.set(page.totalPages);
      },
      error: () => this._error.set('Erro ao carregar mercados.'),
    });
  }

  updateFilters(partial: Partial<MarketFilters>): void {
    this._filters.update(current => ({ ...current, ...partial, page: 0 }));
    this.loadMarkets();
  }

  changePage(page: number): void {
    this._filters.update(current => ({ ...current, page }));
    this._currentPage.set(page);
    this.loadMarkets();
  }
}

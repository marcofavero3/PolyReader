import { Injectable, inject, signal, computed } from '@angular/core';
import { finalize } from 'rxjs';
import { TraderRepository } from '../data/repositories/trader.repository';
import { FavoriteRepository } from '../data/repositories/favorite.repository';
import { TraderState, LeaderboardFilters } from '../state/trader.state';
import { NotificationService } from '../core/services/notification.service';
import { TraderDetail } from '../domain/models/trader.model';

@Injectable({ providedIn: 'root' })
export class TraderFacade {
  private readonly traderRepository    = inject(TraderRepository);
  private readonly favoriteRepository  = inject(FavoriteRepository);
  private readonly traderState         = inject(TraderState);
  private readonly notificationService = inject(NotificationService);

  private readonly _selectedTrader    = signal<TraderDetail | null>(null);
  private readonly _detailLoading     = signal(false);

  // Estado público
  readonly traders        = this.traderState.traders;
  readonly isLoading      = this.traderState.isLoading;
  readonly filters        = this.traderState.filters;
  readonly hasTraders     = this.traderState.hasTraders;
  readonly error          = this.traderState.error;
  readonly selectedTrader = this._selectedTrader.asReadonly();
  readonly detailLoading  = this._detailLoading.asReadonly();

  readonly favoriteCount  = this.traderState.favoriteCount;

  /**
   * Caso de Uso: Carregar leaderboard com filtros atuais
   */
  loadLeaderboard(): void {
    this.traderState.setLoading(true);
    this.traderState.setError(null);

    const filters = this.traderState.filters();

    this.traderRepository.getLeaderboard(filters).pipe(
      finalize(() => this.traderState.setLoading(false))
    ).subscribe({
      next:  traders => {
        this.traderState.setTraders(traders);
        this.loadAndMarkFavorites();
      },
      error: () => {
        this.traderState.setError('Erro ao carregar o leaderboard.');
      },
    });
  }

  /**
   * Caso de Uso: Atualizar filtros e recarregar
   */
  updateFilters(partial: Partial<LeaderboardFilters>): void {
    this.traderState.updateFilters(partial);
    this.loadLeaderboard();
  }

  /**
   * Caso de Uso: Carregar detalhe de um trader
   */
  loadTraderDetail(walletAddress: string): void {
    this._detailLoading.set(true);
    this._selectedTrader.set(null);

    this.traderRepository.getPositionsByWallet(walletAddress).pipe(
      finalize(() => this._detailLoading.set(false))
    ).subscribe({
      next:  detail => this._selectedTrader.set(detail),
      error: () => {
        this.notificationService.showError('Erro ao carregar detalhes do trader.');
      },
    });
  }

  /**
   * Caso de Uso: Favoritar / desfavoritar trader
   * Otimista: atualiza UI imediatamente, reverte em caso de erro
   */
  toggleFavorite(walletAddress: string): void {
    const trader = this.traders().find(t => t.walletAddress === walletAddress);
    if (!trader) return;

    // Atualização otimista
    this.traderState.toggleFavoriteInList(walletAddress);

    const action$ = trader.isFavorite
      ? this.favoriteRepository.remove(walletAddress)
      : this.favoriteRepository.add(walletAddress);

    action$.subscribe({
      error: () => {
        // Reverte em caso de erro
        this.traderState.toggleFavoriteInList(walletAddress);
        this.notificationService.showError('Erro ao atualizar favoritos.');
      },
    });
  }

  private loadAndMarkFavorites(): void {
    this.favoriteRepository.getFavoriteAddresses().subscribe({
      next:  addresses => this.traderState.markFavorites(addresses),
      error: () => { /* Silencioso — favoritos não são críticos */ },
    });
  }
}

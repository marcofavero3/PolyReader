import { Injectable, inject, signal, computed } from '@angular/core';
import { finalize } from 'rxjs';
import { FavoriteRepository, FavoriteWithPositions } from '../data/repositories/favorite.repository';
import { NotificationService } from '../core/services/notification.service';

@Injectable({ providedIn: 'root' })
export class FavoriteFacade {
  private readonly favoriteRepository  = inject(FavoriteRepository);
  private readonly notificationService = inject(NotificationService);

  private readonly _favorites  = signal<FavoriteWithPositions[]>([]);
  private readonly _isLoading  = signal(false);
  private readonly _error      = signal<string | null>(null);

  readonly favorites     = this._favorites.asReadonly();
  readonly isLoading     = this._isLoading.asReadonly();
  readonly error         = this._error.asReadonly();
  readonly hasFavorites  = computed(() => this._favorites().length > 0);
  readonly favoriteCount = computed(() => this._favorites().length);

  readonly traderNames = computed(() =>
    this._favorites().map(f => ({
      walletAddress: f.trader.walletAddress,
      displayName:   f.trader.displayName,
    }))
  );

  loadFavorites(): void {
    this._isLoading.set(true);
    this._error.set(null);

    this.favoriteRepository.getFavorites().pipe(
      finalize(() => this._isLoading.set(false))
    ).subscribe({
      next:  favorites => this._favorites.set(favorites),
      error: () => this._error.set('Erro ao carregar favoritos.'),
    });
  }

  removeFavorite(walletAddress: string): void {
    // Atualização otimista
    this._favorites.update(list =>
      list.filter(f => f.trader.walletAddress !== walletAddress)
    );

    this.favoriteRepository.remove(walletAddress).subscribe({
      error: () => {
        this.notificationService.showError('Erro ao remover favorito.');
        this.loadFavorites(); // Recarrega para restaurar estado
      },
    });
  }
}

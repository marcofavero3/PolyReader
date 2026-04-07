import { Component, ChangeDetectionStrategy, inject, OnInit, signal, computed } from '@angular/core';
import { FavoriteFacade } from '../../../application/favorite.facade';
import { LoadingSkeletonComponent } from '../../../shared/components/loading-skeleton/loading-skeleton.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../../shared/components/error-state/error-state.component';
import { TraderAvatarComponent } from '../../../shared/components/trader-avatar/trader-avatar.component';
import { ConfidenceIndicatorComponent } from '../../../shared/components/confidence-indicator/confidence-indicator.component';
import { CurrencyCompactPipe } from '../../../shared/pipes/currency-compact.pipe';
import { RoiFormatPipe } from '../../../shared/pipes/roi-format.pipe';
import { TimeLeftPipe } from '../../../shared/pipes/time-left.pipe';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-favorites',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    LoadingSkeletonComponent, EmptyStateComponent, ErrorStateComponent,
    TraderAvatarComponent, ConfidenceIndicatorComponent,
    CurrencyCompactPipe, TimeLeftPipe,
  ],
  template: `
    <div>
      <div class="mb-6">
        <h2 class="text-2xl font-bold text-text-primary">⭐ Favoritos</h2>
        <p class="text-text-muted text-sm mt-1">Posições abertas dos traders que você acompanha</p>
      </div>

      @if (isLoading()) {
        <app-loading-skeleton variant="trader-card" [count]="6" />
      }

      @else if (error()) {
        <app-error-state [message]="error()!" (retry)="reload()" />
      }

      @else if (!hasFavorites()) {
        <app-empty-state
          icon="⭐"
          title="Nenhum favorito ainda"
          description="Favorite traders no leaderboard para ver as posições abertas aqui."
        />
      }

      @else {
        <!-- Trader filter chips -->
        <div class="flex gap-2 overflow-x-auto pb-2 mb-4" role="group" aria-label="Filtrar por trader">
          <button
            class="chip flex-shrink-0"
            [class.chip-active]="!selectedTrader()"
            (click)="selectedTrader.set(null)"
          >
            Todos ({{ allPositions().length }})
          </button>
          @for (name of traderNames(); track name.walletAddress) {
            <button
              class="chip flex-shrink-0"
              [class.chip-active]="selectedTrader() === name.walletAddress"
              (click)="selectedTrader.set(name.walletAddress)"
            >
              {{ name.displayName }}
            </button>
          }
        </div>

        <!-- Position cards -->
        @if (filteredPositions().length === 0) {
          <app-empty-state
            icon="📋"
            title="Nenhuma posição aberta"
            description="Este trader não tem posições abertas no momento."
          />
        } @else {
          <div class="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
            @for (item of filteredPositions(); track item.position.id) {
              <div class="card space-y-3">
                <!-- Trader info -->
                <div class="flex items-center gap-2">
                  <app-trader-avatar
                    [displayName]="item.traderName"
                    [walletAddress]="item.walletAddress"
                    size="sm"
                  />
                  <span class="text-sm font-medium text-text-secondary truncate">{{ item.traderName }}</span>
                </div>

                <!-- Market question -->
                <p class="text-sm text-text-primary font-medium leading-snug truncate-2">
                  {{ item.position.market.question }}
                </p>

                <!-- Side + Confidence -->
                <div class="flex items-center justify-between">
                  <span class="badge" [class.badge-yes]="item.position.side === 'YES'" [class.badge-no]="item.position.side === 'NO'">
                    {{ item.position.side }}
                  </span>
                  <app-confidence-indicator [level]="item.position.confidenceLevel" [showLabel]="true" />
                </div>

                <!-- Price -->
                <div class="flex items-center justify-between text-sm">
                  <div>
                    <p class="text-xs text-text-muted">Entrada → Atual</p>
                    <p class="font-mono">
                      <span class="text-text-muted">{{ (item.position.entryPrice * 100).toFixed(0) }}¢</span>
                      <span class="mx-1 text-text-muted">→</span>
                      <span [class.text-profit]="item.position.currentPrice >= item.position.entryPrice"
                            [class.text-loss]="item.position.currentPrice < item.position.entryPrice">
                        {{ (item.position.currentPrice * 100).toFixed(0) }}¢
                      </span>
                    </p>
                  </div>
                  <div class="text-right">
                    <p class="text-xs text-text-muted">Lucro</p>
                    <p class="font-mono font-bold"
                       [class.text-profit]="item.position.currentProfit >= 0"
                       [class.text-loss]="item.position.currentProfit < 0">
                      {{ item.position.currentProfit | currencyCompact }}
                    </p>
                  </div>
                </div>

                <!-- Footer -->
                <div class="flex items-center justify-between pt-1 border-t border-bg-border">
                  <span class="text-xs text-text-muted">
                    Encerra: {{ item.position.market.endDate | timeLeft }}
                  </span>
                  <a
                    [href]="polymarketUrl + item.position.market.polymarketConditionId"
                    target="_blank"
                    rel="noopener noreferrer"
                    class="text-xs text-brand hover:text-brand-hover flex items-center gap-1"
                    aria-label="Ver no Polymarket (abre nova aba)"
                  >
                    Polymarket
                    <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                            d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"/>
                    </svg>
                  </a>
                </div>
              </div>
            }
          </div>
        }
      }
    </div>
  `,
})
export class FavoritesComponent implements OnInit {
  private readonly favFacade = inject(FavoriteFacade);

  readonly isLoading    = this.favFacade.isLoading;
  readonly error        = this.favFacade.error;
  readonly hasFavorites = this.favFacade.hasFavorites;
  readonly traderNames  = this.favFacade.traderNames;
  readonly polymarketUrl = environment.polymarketUrl;

  readonly selectedTrader = signal<string | null>(null);

  readonly allPositions = computed(() =>
    this.favFacade.favorites().flatMap(f =>
      f.openPositions.map(p => ({
        position:    p,
        traderName:  f.trader.displayName,
        walletAddress: f.trader.walletAddress,
      }))
    )
  );

  readonly filteredPositions = computed(() => {
    const wallet = this.selectedTrader();
    return wallet
      ? this.allPositions().filter(p => p.walletAddress === wallet)
      : this.allPositions();
  });

  ngOnInit(): void {
    this.favFacade.loadFavorites();
  }

  reload(): void {
    this.favFacade.loadFavorites();
  }
}

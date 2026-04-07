import {
  Component, ChangeDetectionStrategy, inject, OnInit
} from '@angular/core';
import { Router } from '@angular/router';
import { TraderFacade } from '../../../application/trader.facade';
import { TraderAvatarComponent } from '../../../shared/components/trader-avatar/trader-avatar.component';
import { LoadingSkeletonComponent } from '../../../shared/components/loading-skeleton/loading-skeleton.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../../shared/components/error-state/error-state.component';
import { CurrencyCompactPipe } from '../../../shared/pipes/currency-compact.pipe';
import { RoiFormatPipe } from '../../../shared/pipes/roi-format.pipe';
import { WalletShortPipe } from '../../../shared/pipes/wallet-short.pipe';
import { Trader } from '../../../domain/models/trader.model';
import { Period, ALL_PERIODS, PERIOD_LABELS } from '../../../domain/enums/period.enum';
import { Category, ALL_CATEGORIES, CATEGORY_LABELS } from '../../../domain/enums/category.enum';
import { LeaderboardSort } from '../../../state/trader.state';

@Component({
  selector: 'app-leaderboard',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    TraderAvatarComponent,
    LoadingSkeletonComponent,
    EmptyStateComponent,
    ErrorStateComponent,
    CurrencyCompactPipe,
    RoiFormatPipe,
    WalletShortPipe,
  ],
  template: `
    <div>
      <!-- Page header -->
      <div class="mb-6">
        <h2 class="text-2xl font-bold text-text-primary">🏆 Leaderboard</h2>
        <p class="text-text-muted text-sm mt-1">
          Os traders com melhor desempenho no Polymarket
        </p>
      </div>

      <!-- Filters -->
      <div class="card-elevated p-4 mb-4 space-y-3 sticky top-0 z-10 backdrop-blur-md bg-bg-elevated/95">

        <!-- Period tabs + Sort -->
        <div class="flex flex-wrap items-center justify-between gap-3">

          <!-- Period tabs -->
          <div class="flex gap-1 bg-bg-surface rounded-lg p-1" role="tablist" aria-label="Período">
            @for (period of periods; track period) {
              <button
                role="tab"
                [attr.aria-selected]="selectedPeriod() === period"
                class="tab"
                [class.tab-active]="selectedPeriod() === period"
                (click)="selectPeriod(period)"
              >
                {{ periodLabels[period] }}
              </button>
            }
          </div>

          <!-- Sort buttons -->
          <div class="flex gap-1" role="group" aria-label="Ordenar por">
            @for (sort of sortOptions; track sort.value) {
              <button
                class="chip"
                [class.chip-active]="selectedSort() === sort.value"
                (click)="selectSort(sort.value)"
                [attr.aria-pressed]="selectedSort() === sort.value"
              >
                {{ sort.label }}
              </button>
            }
          </div>
        </div>

        <!-- Category chips -->
        <div class="flex gap-2 overflow-x-auto pb-1 scrollbar-hide" role="group" aria-label="Filtrar por categoria">
          <button
            class="chip flex-shrink-0"
            [class.chip-active]="!selectedCategory()"
            (click)="selectCategory(null)"
            aria-pressed="{{ !selectedCategory() }}"
          >
            Todos
          </button>
          @for (cat of categories; track cat) {
            <button
              class="chip flex-shrink-0"
              [class.chip-active]="selectedCategory() === cat"
              (click)="selectCategory(cat)"
              [attr.aria-pressed]="selectedCategory() === cat"
            >
              {{ categoryLabels[cat] }}
            </button>
          }
        </div>
      </div>

      <!-- Loading -->
      @if (isLoading()) {
        <app-loading-skeleton variant="trader-card" [count]="10" />
      }

      <!-- Error -->
      @else if (error()) {
        <app-error-state
          [message]="error()!"
          (retry)="reload()"
        />
      }

      <!-- Empty -->
      @else if (!hasTraders()) {
        <app-empty-state
          icon="🔍"
          title="Nenhum trader encontrado"
          description="Tente ajustar os filtros para ver resultados."
        />
      }

      <!-- Trader list -->
      @else {
        <div class="space-y-2" role="list" aria-label="Lista de traders">
          @for (trader of traders(); track trader.walletAddress; let i = $index) {
            <div
              class="card flex items-center gap-3 lg:gap-4 cursor-pointer group"
              role="listitem"
              (click)="goToDetail(trader.walletAddress)"
              (keydown.enter)="goToDetail(trader.walletAddress)"
              tabindex="0"
              [attr.aria-label]="'Ver detalhes de ' + trader.displayName"
            >
              <!-- Rank -->
              <span class="text-text-muted text-sm font-mono w-6 text-center flex-shrink-0">
                {{ rankDisplay(i) }}
              </span>

              <!-- Avatar -->
              <app-trader-avatar
                [displayName]="trader.displayName"
                [walletAddress]="trader.walletAddress"
                size="md"
              />

              <!-- Name + wallet -->
              <div class="flex-1 min-w-0">
                <p class="text-sm font-semibold text-text-primary truncate group-hover:text-brand transition-colors">
                  {{ trader.displayName }}
                </p>
                <p class="text-xs text-text-muted font-mono">
                  {{ trader.walletAddress | walletShort }}
                </p>
              </div>

              <!-- Stats — Profit -->
              <div class="hidden sm:block text-right">
                <p class="text-sm font-bold font-mono text-text-primary">
                  {{ trader.totalProfit | currencyCompact }}
                </p>
                <p class="text-xs text-text-muted">Lucro</p>
              </div>

              <!-- Stats — ROI -->
              <div class="text-right">
                <p
                  class="text-sm font-bold font-mono"
                  [class.text-profit]="trader.realRoi >= 0"
                  [class.text-loss]="trader.realRoi < 0"
                >
                  {{ trader.realRoi | roiFormat }}
                </p>
                <p class="text-xs text-text-muted">ROI</p>
              </div>

              <!-- Stats — Volume -->
              <div class="hidden lg:block text-right">
                <p class="text-sm font-mono text-text-secondary">
                  {{ trader.totalVolume | currencyCompact }}
                </p>
                <p class="text-xs text-text-muted">Volume</p>
              </div>

              <!-- Favorite button -->
              <button
                class="btn-icon flex-shrink-0 transition-transform duration-200"
                [class.scale-110]="trader.isFavorite"
                (click)="toggleFavorite($event, trader)"
                [attr.aria-label]="trader.isFavorite ? 'Remover dos favoritos' : 'Adicionar aos favoritos'"
                [attr.aria-pressed]="trader.isFavorite"
              >
                <svg
                  class="w-5 h-5 transition-colors duration-200"
                  [class.fill-medium]="trader.isFavorite"
                  [class.text-medium]="trader.isFavorite"
                  [class.text-text-muted]="!trader.isFavorite"
                  [attr.fill]="trader.isFavorite ? 'currentColor' : 'none'"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                  aria-hidden="true"
                >
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z"/>
                </svg>
              </button>
            </div>
          }
        </div>
      }
    </div>
  `,
})
export class LeaderboardComponent implements OnInit {
  private readonly traderFacade = inject(TraderFacade);
  private readonly router       = inject(Router);

  readonly traders    = this.traderFacade.traders;
  readonly isLoading  = this.traderFacade.isLoading;
  readonly hasTraders = this.traderFacade.hasTraders;
  readonly filters    = this.traderFacade.filters;
  readonly error      = this.traderFacade.error;

  readonly periods      = ALL_PERIODS;
  readonly periodLabels = PERIOD_LABELS;
  readonly categories   = ALL_CATEGORIES;
  readonly categoryLabels = CATEGORY_LABELS;

  readonly sortOptions: Array<{ value: LeaderboardSort; label: string }> = [
    { value: 'profit', label: 'Lucro' },
    { value: 'roi',    label: 'ROI' },
    { value: 'volume', label: 'Volume' },
  ];

  get selectedPeriod()   { return () => this.filters().period; }
  get selectedSort()     { return () => this.filters().sort; }
  get selectedCategory() { return () => this.filters().category; }

  ngOnInit(): void {
    this.traderFacade.loadLeaderboard();
  }

  reload(): void {
    this.traderFacade.loadLeaderboard();
  }

  selectPeriod(period: Period): void {
    this.traderFacade.updateFilters({ period });
  }

  selectSort(sort: LeaderboardSort): void {
    this.traderFacade.updateFilters({ sort });
  }

  selectCategory(category: Category | null): void {
    this.traderFacade.updateFilters({ category });
  }

  toggleFavorite(event: Event, trader: Trader): void {
    event.stopPropagation();
    this.traderFacade.toggleFavorite(trader.walletAddress);
  }

  goToDetail(walletAddress: string): void {
    this.router.navigate(['/dashboard/traders', walletAddress]);
  }

  rankDisplay(index: number): string {
    if (index === 0) return '🥇';
    if (index === 1) return '🥈';
    if (index === 2) return '🥉';
    return `#${index + 1}`;
  }
}

import { Component, ChangeDetectionStrategy, inject, OnInit } from '@angular/core';
import { OpportunityFacade } from '../../../application/opportunity.facade';
import { LoadingSkeletonComponent } from '../../../shared/components/loading-skeleton/loading-skeleton.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../../shared/components/error-state/error-state.component';
import { ScoreBarComponent } from '../../../shared/components/score-bar/score-bar.component';
import { TraderAvatarComponent } from '../../../shared/components/trader-avatar/trader-avatar.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { CurrencyCompactPipe } from '../../../shared/pipes/currency-compact.pipe';
import { TimeLeftPipe } from '../../../shared/pipes/time-left.pipe';
import { CategoryLabelPipe } from '../../../shared/pipes/category-label.pipe';
import { RoiFormatPipe } from '../../../shared/pipes/roi-format.pipe';
import { ALL_CATEGORIES, CATEGORY_LABELS } from '../../../domain/enums/category.enum';
import { BetOpportunity } from '../../../domain/models/bet-opportunity.model';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-opportunities',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    LoadingSkeletonComponent, EmptyStateComponent, ErrorStateComponent,
    ScoreBarComponent, TraderAvatarComponent, PaginationComponent,
    TimeLeftPipe, CategoryLabelPipe, RoiFormatPipe,
  ],
  template: `
    <div>
      <div class="mb-6">
        <h2 class="text-2xl font-bold text-text-primary">📊 Oportunidades</h2>
        <p class="text-text-muted text-sm mt-1">Oportunidades geradas pelo motor de scoring de smart money</p>
      </div>

      <!-- Filters -->
      <div class="card-elevated p-4 mb-6 space-y-4">
        <div class="flex flex-wrap gap-4">

          <!-- Min Score slider -->
          <div class="flex-1 min-w-48">
            <label class="input-label">Score mínimo: <strong class="text-text-primary">{{ filters().minScore }}</strong></label>
            <input
              type="range"
              min="0" max="100" step="5"
              [value]="filters().minScore"
              (input)="onMinScoreChange($event)"
              class="w-full accent-brand mt-1"
              aria-label="Score mínimo"
            />
          </div>

          <!-- Side filter -->
          <div>
            <label class="input-label">Lado</label>
            <div class="flex gap-1 mt-1">
              @for (side of sides; track side.value) {
                <button
                  class="chip"
                  [class.chip-active]="filters().side === side.value"
                  (click)="updateFilters({ side: side.value })"
                >
                  {{ side.label }}
                </button>
              }
            </div>
          </div>

          <!-- Volume filter -->
          <div>
            <label class="input-label">Volume mínimo</label>
            <select
              class="input mt-1 w-auto"
              (change)="onVolumeChange($event)"
              aria-label="Volume mínimo"
            >
              <option value="">Qualquer</option>
              <option value="10000">$10k+</option>
              <option value="100000">$100k+</option>
              <option value="500000">$500k+</option>
            </select>
          </div>
        </div>

        <!-- Category chips -->
        <div class="flex gap-2 overflow-x-auto pb-1" role="group" aria-label="Categoria">
          <button
            class="chip flex-shrink-0"
            [class.chip-active]="!filters().category"
            (click)="updateFilters({ category: null })"
          >Todos</button>
          @for (cat of categories; track cat) {
            <button
              class="chip flex-shrink-0"
              [class.chip-active]="filters().category === cat"
              (click)="updateFilters({ category: cat })"
            >
              {{ cat | categoryLabel }}
            </button>
          }
        </div>
      </div>

      <!-- Loading -->
      @if (isLoading()) {
        <app-loading-skeleton variant="opportunity-card" [count]="4" />
      }

      @else if (error()) {
        <app-error-state [message]="error()!" (retry)="reload()" />
      }

      @else if (!hasOpportunities()) {
        <app-empty-state
          icon="📊"
          title="Nenhuma oportunidade encontrada"
          description="Ajuste o score mínimo ou a categoria para ver resultados."
        />
      }

      @else {
        <div class="grid gap-4 lg:grid-cols-2">
          @for (opp of opportunities(); track opp.id) {
            <div class="card hover:border-brand/40 space-y-4">

              <!-- Header: category + side -->
              <div class="flex items-start justify-between gap-2">
                <div class="flex gap-2 flex-wrap">
                  <span class="badge badge-brand">{{ opp.market.category | categoryLabel }}</span>
                  <span class="badge" [class.badge-yes]="opp.side === 'YES'" [class.badge-no]="opp.side === 'NO'">
                    {{ opp.side }}
                  </span>
                </div>
                <span class="text-xs text-text-muted flex-shrink-0">{{ opp.market.endDate | timeLeft }}</span>
              </div>

              <!-- Market question -->
              <p class="text-base font-semibold text-text-primary leading-snug truncate-2">
                {{ opp.market.question }}
              </p>

              <!-- Score overall -->
              <div class="flex items-center gap-4">
                <div class="flex-shrink-0 text-center">
                  <span
                    class="text-3xl font-black font-mono"
                    [class.text-profit]="opp.overallScore >= 70"
                    [class.text-medium]="opp.overallScore >= 40 && opp.overallScore < 70"
                    [class.text-loss]="opp.overallScore < 40"
                  >
                    {{ opp.overallScore }}
                  </span>
                  <p class="text-xs text-text-muted">/ 100</p>
                </div>
                <div class="flex-1 space-y-1.5">
                  <app-score-bar [score]="opp.scoreBreakdown.volumeScore"    [showLabel]="true" label="Volume"      [height]="4" />
                  <app-score-bar [score]="opp.scoreBreakdown.liquidityScore" [showLabel]="true" label="Liquidez"    [height]="4" />
                  <app-score-bar [score]="opp.scoreBreakdown.spreadScore"    [showLabel]="true" label="Spread"      [height]="4" />
                  <app-score-bar [score]="opp.scoreBreakdown.traderScore"    [showLabel]="true" label="Smart Money" [height]="4" />
                  <app-score-bar [score]="opp.scoreBreakdown.trendScore"     [showLabel]="true" label="Tendência"   [height]="4" />
                </div>
              </div>

              <!-- Smart money ratio -->
              <div class="bg-bg-elevated rounded-lg px-3 py-2">
                <p class="text-xs text-text-muted mb-1">Ratio Smart Money</p>
                <p class="text-sm font-semibold text-text-primary">
                  <span class="text-brand font-mono">{{ (opp.smartMoneyRatio * 100).toFixed(0) }}%</span>
                  dos top traders apostaram {{ opp.side }}
                </p>
              </div>

              <!-- Top traders -->
              @if (opp.topTraders.length > 0) {
                <div>
                  <p class="text-xs text-text-muted mb-2">Top traders posicionados</p>
                  <div class="flex gap-2">
                    @for (trader of opp.topTraders.slice(0, 3); track trader.walletAddress) {
                      <div class="flex items-center gap-1.5">
                        <app-trader-avatar
                          [displayName]="trader.displayName"
                          [walletAddress]="trader.walletAddress"
                          size="sm"
                        />
                        <div>
                          <p class="text-xs font-medium text-text-primary truncate max-w-16">{{ trader.displayName }}</p>
                          <p class="text-xs font-mono"
                             [class.text-profit]="trader.realRoi >= 0"
                             [class.text-loss]="trader.realRoi < 0">
                            {{ trader.realRoi | roiFormat }}
                          </p>
                        </div>
                      </div>
                    }
                  </div>
                </div>
              }

              <!-- Reasoning -->
              <p class="text-xs text-text-muted leading-relaxed border-t border-bg-border pt-3">
                {{ opp.reasoning }}
              </p>

              <!-- Polymarket link -->
              <div class="flex justify-end">
                <a
                  [href]="polymarketUrl + opp.market.polymarketConditionId"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="btn-secondary text-sm flex items-center gap-1"
                  aria-label="Ver no Polymarket (abre nova aba)"
                >
                  Ver no Polymarket
                  <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"/>
                  </svg>
                </a>
              </div>
            </div>
          }
        </div>

        <app-pagination
          [currentPage]="filters().page"
          [totalPages]="totalPages()"
          [totalElements]="totalElements()"
          (pageChange)="changePage($event)"
        />
      }
    </div>
  `,
})
export class OpportunitiesComponent implements OnInit {
  private readonly opportunityFacade = inject(OpportunityFacade);

  readonly opportunities    = this.opportunityFacade.opportunities;
  readonly isLoading        = this.opportunityFacade.isLoading;
  readonly error            = this.opportunityFacade.error;
  readonly hasOpportunities = this.opportunityFacade.hasOpportunities;
  readonly filters          = this.opportunityFacade.filters;
  readonly totalElements    = this.opportunityFacade.totalElements;
  readonly totalPages       = this.opportunityFacade.totalPages;
  readonly polymarketUrl    = environment.polymarketUrl;

  readonly categories = ALL_CATEGORIES;

  readonly sides = [
    { value: 'ALL' as const, label: 'Todos' },
    { value: 'YES' as const, label: 'YES' },
    { value: 'NO'  as const, label: 'NO' },
  ];

  ngOnInit(): void {
    this.opportunityFacade.loadOpportunities();
  }

  reload(): void {
    this.opportunityFacade.loadOpportunities();
  }

  updateFilters(partial: Parameters<typeof this.opportunityFacade.updateFilters>[0]): void {
    this.opportunityFacade.updateFilters(partial);
  }

  changePage(page: number): void {
    this.opportunityFacade.changePage(page);
  }

  onMinScoreChange(event: Event): void {
    const value = Number((event.target as HTMLInputElement).value);
    this.opportunityFacade.updateFilters({ minScore: value });
  }

  onVolumeChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.opportunityFacade.updateFilters({ minVolume: value ? Number(value) : null });
  }
}

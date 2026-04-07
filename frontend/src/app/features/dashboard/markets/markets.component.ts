import { Component, ChangeDetectionStrategy, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarketFacade } from '../../../application/market.facade';
import { LoadingSkeletonComponent } from '../../../shared/components/loading-skeleton/loading-skeleton.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../../shared/components/error-state/error-state.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { CurrencyCompactPipe } from '../../../shared/pipes/currency-compact.pipe';
import { TimeLeftPipe } from '../../../shared/pipes/time-left.pipe';
import { CategoryLabelPipe } from '../../../shared/pipes/category-label.pipe';
import { ALL_CATEGORIES, CATEGORY_LABELS, Category } from '../../../domain/enums/category.enum';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-markets',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    FormsModule,
    LoadingSkeletonComponent, EmptyStateComponent, ErrorStateComponent, PaginationComponent,
    CurrencyCompactPipe, TimeLeftPipe, CategoryLabelPipe,
  ],
  template: `
    <div>
      <div class="mb-6">
        <h2 class="text-2xl font-bold text-text-primary">🌐 Mercados</h2>
        <p class="text-text-muted text-sm mt-1">Todos os mercados ativos no Polymarket</p>
      </div>

      <!-- Filters -->
      <div class="card-elevated p-4 mb-6 space-y-3">
        <div class="flex flex-wrap gap-3">

          <!-- Search -->
          <div class="flex-1 min-w-56">
            <input
              type="search"
              class="input"
              placeholder="Buscar mercado..."
              (input)="onSearch($event)"
              aria-label="Buscar mercado"
            />
          </div>

          <!-- Status -->
          <div class="flex gap-1" role="group" aria-label="Status do mercado">
            @for (status of statuses; track status.value) {
              <button
                class="chip"
                [class.chip-active]="activeStatus() === status.value"
                (click)="setStatus(status.value)"
              >
                {{ status.label }}
              </button>
            }
          </div>

          <!-- Sort -->
          <select
            class="input w-auto"
            (change)="onSortChange($event)"
            aria-label="Ordenar por"
          >
            <option value="">Ordenar por</option>
            <option value="volume">Volume</option>
            <option value="liquidity">Liquidez</option>
            <option value="endDate">Data de encerramento</option>
          </select>
        </div>

        <!-- Category chips -->
        <div class="flex gap-2 overflow-x-auto pb-1" role="group" aria-label="Categoria">
          <button
            class="chip flex-shrink-0"
            [class.chip-active]="!selectedCategory()"
            (click)="selectCategory(null)"
          >Todos</button>
          @for (cat of categories; track cat) {
            <button
              class="chip flex-shrink-0"
              [class.chip-active]="selectedCategory() === cat"
              (click)="selectCategory(cat)"
            >
              {{ cat | categoryLabel }}
            </button>
          }
        </div>
      </div>

      <!-- Loading -->
      @if (isLoading()) {
        <app-loading-skeleton variant="market-card" [count]="10" />
      }

      @else if (error()) {
        <app-error-state [message]="error()!" (retry)="reload()" />
      }

      @else if (!hasMarkets()) {
        <app-empty-state icon="🌐" title="Nenhum mercado encontrado" description="Ajuste os filtros para ver resultados." />
      }

      @else {
        <div class="space-y-3">
          @for (market of markets(); track market.polymarketConditionId) {
            <div class="card hover:border-brand/40">
              <!-- Header -->
              <div class="flex items-start justify-between gap-3 mb-3">
                <p class="text-sm font-semibold text-text-primary leading-snug flex-1">
                  {{ market.question }}
                </p>
                <span class="badge badge-brand flex-shrink-0">{{ market.category | categoryLabel }}</span>
              </div>

              <!-- Prices -->
              <div class="flex gap-3 mb-3">
                <div class="flex items-center gap-2 bg-profit/10 rounded-lg px-3 py-1.5 flex-1">
                  <span class="text-xs text-profit font-bold">YES</span>
                  <span class="text-sm font-mono font-bold text-profit">{{ (market.currentPriceYes * 100).toFixed(0) }}¢</span>
                </div>
                <div class="flex items-center gap-2 bg-loss/10 rounded-lg px-3 py-1.5 flex-1">
                  <span class="text-xs text-loss font-bold">NO</span>
                  <span class="text-sm font-mono font-bold text-loss">{{ (market.currentPriceNo * 100).toFixed(0) }}¢</span>
                </div>
              </div>

              <!-- Stats -->
              <div class="flex flex-wrap gap-4 text-xs text-text-muted">
                <div>
                  <span class="text-text-secondary font-medium mr-1">Vol 24h:</span>
                  <span class="font-mono">{{ market.volume24h | currencyCompact }}</span>
                </div>
                <div>
                  <span class="text-text-secondary font-medium mr-1">Liquidez:</span>
                  <span class="font-mono">{{ market.totalLiquidity | currencyCompact }}</span>
                </div>
                <div>
                  <span class="text-text-secondary font-medium mr-1">Spread:</span>
                  <span class="font-mono">{{ market.spread.toFixed(2) }}%</span>
                </div>
                <div class="ml-auto">
                  <span>{{ market.endDate | timeLeft }}</span>
                </div>
              </div>

              <!-- Polymarket link -->
              <div class="flex justify-end mt-3 pt-3 border-t border-bg-border">
                <a
                  [href]="polymarketUrl + market.polymarketConditionId"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="text-xs text-brand hover:text-brand-hover flex items-center gap-1"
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
          [currentPage]="currentPage()"
          [totalPages]="totalPages()"
          [totalElements]="totalElements()"
          (pageChange)="changePage($event)"
        />
      }
    </div>
  `,
})
export class MarketsComponent implements OnInit {
  private readonly marketFacade = inject(MarketFacade);

  readonly markets       = this.marketFacade.markets;
  readonly isLoading     = this.marketFacade.isLoading;
  readonly error         = this.marketFacade.error;
  readonly hasMarkets    = this.marketFacade.hasMarkets;
  readonly filters       = this.marketFacade.filters;
  readonly currentPage   = this.marketFacade.currentPage;
  readonly totalPages    = this.marketFacade.totalPages;
  readonly totalElements = this.marketFacade.totalElements;
  readonly polymarketUrl = environment.polymarketUrl;

  readonly categories = ALL_CATEGORIES;

  readonly statuses = [
    { value: 'active',    label: 'Ativos' },
    { value: 'resolved',  label: 'Resolvidos' },
    { value: 'all',       label: 'Todos' },
  ];

  get selectedCategory() { return () => this.filters().category; }
  get activeStatus() { return () => this.filters().active === true ? 'active' : this.filters().resolved === true ? 'resolved' : 'all'; }

  ngOnInit(): void {
    this.marketFacade.loadMarkets();
  }

  reload(): void {
    this.marketFacade.loadMarkets();
  }

  onSearch(event: Event): void {
    const query = (event.target as HTMLInputElement).value;
    this.marketFacade.updateFilters({ query: query || undefined });
  }

  selectCategory(cat: Category | null): void {
    this.marketFacade.updateFilters({ category: cat });
  }

  setStatus(status: string): void {
    if (status === 'active')   this.marketFacade.updateFilters({ active: true,  resolved: false });
    if (status === 'resolved') this.marketFacade.updateFilters({ active: false, resolved: true });
    if (status === 'all')      this.marketFacade.updateFilters({ active: undefined, resolved: undefined });
  }

  onSortChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value as 'volume' | 'liquidity' | 'endDate';
    if (value) this.marketFacade.updateFilters({ sort: value });
  }

  changePage(page: number): void {
    this.marketFacade.changePage(page);
  }
}

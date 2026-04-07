import {
  Component, ChangeDetectionStrategy, inject, OnInit, signal, computed
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { TraderFacade } from '../../../application/trader.facade';
import { FavoriteFacade } from '../../../application/favorite.facade';
import { TraderAvatarComponent } from '../../../shared/components/trader-avatar/trader-avatar.component';
import { LoadingSkeletonComponent } from '../../../shared/components/loading-skeleton/loading-skeleton.component';
import { ConfidenceIndicatorComponent } from '../../../shared/components/confidence-indicator/confidence-indicator.component';
import { ScoreBarComponent } from '../../../shared/components/score-bar/score-bar.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { CurrencyCompactPipe } from '../../../shared/pipes/currency-compact.pipe';
import { RoiFormatPipe } from '../../../shared/pipes/roi-format.pipe';
import { WalletShortPipe } from '../../../shared/pipes/wallet-short.pipe';
import { TimeLeftPipe } from '../../../shared/pipes/time-left.pipe';
import { CategoryLabelPipe } from '../../../shared/pipes/category-label.pipe';
import { ConfidenceLabelPipe } from '../../../shared/pipes/confidence-label.pipe';
import { TraderPosition } from '../../../domain/models/trader-position.model';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-trader-detail',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    TraderAvatarComponent,
    LoadingSkeletonComponent,
    ConfidenceIndicatorComponent,
    EmptyStateComponent,
    CurrencyCompactPipe,
    RoiFormatPipe,
    WalletShortPipe,
    TimeLeftPipe,
  ],
  template: `
    @if (isLoading()) {
      <div class="space-y-4">
        <div class="card flex gap-4">
          <div class="skeleton w-16 h-16 rounded-full"></div>
          <div class="flex-1 space-y-3">
            <div class="skeleton h-6 w-48 rounded"></div>
            <div class="flex gap-6">
              <div class="skeleton h-4 w-20 rounded"></div>
              <div class="skeleton h-4 w-20 rounded"></div>
              <div class="skeleton h-4 w-20 rounded"></div>
            </div>
          </div>
        </div>
        <app-loading-skeleton variant="position-row" [count]="8" />
      </div>
    }

    @else if (trader()) {
      <div class="space-y-6">

        <!-- Header -->
        <div class="card flex flex-col sm:flex-row gap-4">
          <div class="flex items-start gap-4 flex-1">
            <app-trader-avatar
              [displayName]="trader()!.displayName"
              [walletAddress]="trader()!.walletAddress"
              size="xl"
            />
            <div>
              <h2 class="text-2xl font-bold text-text-primary">{{ trader()!.displayName }}</h2>
              <p class="text-text-muted text-sm font-mono">{{ trader()!.walletAddress | walletShort : 10 : 6 }}</p>

              <!-- Stats row -->
              <div class="flex flex-wrap gap-6 mt-3">
                <div>
                  <p class="text-xs text-text-muted mb-0.5">Lucro Total</p>
                  <p class="font-bold font-mono text-text-primary">{{ trader()!.totalProfit | currencyCompact }}</p>
                </div>
                <div>
                  <p class="text-xs text-text-muted mb-0.5">ROI Real</p>
                  <p
                    class="font-bold font-mono"
                    [class.text-profit]="trader()!.realRoi >= 0"
                    [class.text-loss]="trader()!.realRoi < 0"
                  >
                    {{ trader()!.realRoi | roiFormat }}
                  </p>
                </div>
                <div>
                  <p class="text-xs text-text-muted mb-0.5">Volume</p>
                  <p class="font-mono text-text-secondary">{{ trader()!.totalVolume | currencyCompact }}</p>
                </div>
                <div>
                  <p class="text-xs text-text-muted mb-0.5">Apostas</p>
                  <p class="font-mono text-text-secondary">{{ trader()!.totalTrades }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- Actions -->
          <div class="flex sm:flex-col gap-2 sm:items-end">
            <button
              class="btn-icon w-auto px-3 gap-2 flex"
              (click)="toggleFavorite()"
              [attr.aria-pressed]="isFavorite()"
              [attr.aria-label]="isFavorite() ? 'Remover dos favoritos' : 'Adicionar aos favoritos'"
            >
              <svg
                class="w-5 h-5 transition-colors"
                [class.text-medium]="isFavorite()"
                [class.text-text-muted]="!isFavorite()"
                [attr.fill]="isFavorite() ? 'currentColor' : 'none'"
                stroke="currentColor"
                viewBox="0 0 24 24"
                aria-hidden="true"
              >
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z"/>
              </svg>
              <span class="text-sm">{{ isFavorite() ? 'Favoritado' : 'Favoritar' }}</span>
            </button>

            <a
              [href]="polymarketUrl + trader()!.walletAddress"
              target="_blank"
              rel="noopener noreferrer"
              class="btn-ghost text-sm flex items-center gap-1"
              aria-label="Ver perfil no Polymarket (abre nova aba)"
            >
              Ver no Polymarket
              <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"/>
              </svg>
            </a>
          </div>
        </div>

        <!-- Positions tabs -->
        <div>
          <div class="flex gap-1 border-b border-bg-border mb-4" role="tablist">
            <button
              role="tab"
              [attr.aria-selected]="activeTab() === 'open'"
              class="tab pb-3 rounded-none border-b-2 border-transparent"
              [class.border-brand]="activeTab() === 'open'"
              [class.text-text-primary]="activeTab() === 'open'"
              (click)="activeTab.set('open')"
            >
              Abertas ({{ trader()!.openPositions.length }})
            </button>
            <button
              role="tab"
              [attr.aria-selected]="activeTab() === 'closed'"
              class="tab pb-3 rounded-none border-b-2 border-transparent"
              [class.border-brand]="activeTab() === 'closed'"
              [class.text-text-primary]="activeTab() === 'closed'"
              (click)="activeTab.set('closed')"
            >
              Fechadas ({{ trader()!.closedPositions.length }})
            </button>
          </div>

          <!-- Positions table -->
          @if (currentPositions().length === 0) {
            <app-empty-state
              icon="📋"
              [title]="activeTab() === 'open' ? 'Nenhuma posição aberta' : 'Nenhuma posição fechada'"
              [description]="activeTab() === 'open' ? 'Este trader não tem posições abertas no momento.' : 'Nenhuma posição fechada registrada.'"
            />
          } @else {
            <div class="overflow-x-auto">
              <table class="w-full text-sm" aria-label="Posições do trader">
                <thead>
                  <tr class="text-left text-text-muted text-xs border-b border-bg-border">
                    <th class="pb-2 font-medium">Evento</th>
                    <th class="pb-2 font-medium">Aposta</th>
                    <th class="pb-2 font-medium">Confiança</th>
                    <th class="pb-2 font-medium text-right">Entrada</th>
                    <th class="pb-2 font-medium text-right">Atual</th>
                    <th class="pb-2 font-medium text-right">Investido</th>
                    <th class="pb-2 font-medium text-right">ROI</th>
                    <th class="pb-2 font-medium text-right">Encerra</th>
                  </tr>
                </thead>
                <tbody>
                  @for (pos of currentPositions(); track pos.id) {
                    <tr class="border-b border-bg-border/50 hover:bg-bg-elevated/30 transition-colors">
                      <td class="py-3 pr-4 max-w-xs">
                        <p class="truncate-2 text-text-primary text-xs leading-snug" [title]="pos.market.question">
                          {{ pos.market.question }}
                        </p>
                      </td>
                      <td class="py-3 pr-4">
                        <span class="badge" [class.badge-yes]="pos.side === 'YES'" [class.badge-no]="pos.side === 'NO'">
                          {{ pos.side }}
                        </span>
                      </td>
                      <td class="py-3 pr-4">
                        <app-confidence-indicator [level]="pos.confidenceLevel" [showLabel]="false" />
                      </td>
                      <td class="py-3 pr-4 text-right font-mono text-text-secondary">
                        {{ (pos.entryPrice * 100).toFixed(0) }}¢
                      </td>
                      <td class="py-3 pr-4 text-right font-mono">
                        <span [class.text-profit]="pos.currentPrice >= pos.entryPrice"
                              [class.text-loss]="pos.currentPrice < pos.entryPrice">
                          {{ (pos.currentPrice * 100).toFixed(0) }}¢
                        </span>
                      </td>
                      <td class="py-3 pr-4 text-right font-mono text-text-secondary">
                        {{ pos.investedAmount | currencyCompact }}
                      </td>
                      <td class="py-3 pr-4 text-right font-mono"
                          [class.text-profit]="pos.currentRoi >= 0"
                          [class.text-loss]="pos.currentRoi < 0">
                        {{ pos.currentRoi | roiFormat }}
                      </td>
                      <td class="py-3 text-right text-text-muted text-xs">
                        {{ pos.market.endDate | timeLeft }}
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </div>
      </div>
    }

    @else {
      <app-empty-state
        icon="🔍"
        title="Trader não encontrado"
        description="Verifique o endereço da carteira e tente novamente."
      />
    }
  `,
})
export class TraderDetailComponent implements OnInit {
  private readonly route        = inject(ActivatedRoute);
  private readonly traderFacade = inject(TraderFacade);
  private readonly favFacade    = inject(FavoriteFacade);

  readonly trader    = this.traderFacade.selectedTrader;
  readonly isLoading = this.traderFacade.detailLoading;
  readonly activeTab = signal<'open' | 'closed'>('open');
  readonly polymarketUrl = environment.polymarketUrl;

  readonly isFavorite = computed(() => {
    const t = this.trader();
    if (!t) return false;
    return this.favFacade.favorites().some(f => f.trader.walletAddress === t.walletAddress);
  });

  readonly currentPositions = computed<TraderPosition[]>(() => {
    const t = this.trader();
    if (!t) return [];
    return this.activeTab() === 'open' ? t.openPositions : t.closedPositions;
  });

  ngOnInit(): void {
    const wallet = this.route.snapshot.paramMap.get('walletAddress') ?? '';
    this.traderFacade.loadTraderDetail(wallet);
    this.favFacade.loadFavorites();
  }

  toggleFavorite(): void {
    const t = this.trader();
    if (t) this.traderFacade.toggleFavorite(t.walletAddress);
  }
}

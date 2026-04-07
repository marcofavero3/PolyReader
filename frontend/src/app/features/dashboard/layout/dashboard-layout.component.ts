import {
  Component, ChangeDetectionStrategy, inject, signal, OnInit, OnDestroy
} from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet, Router, NavigationEnd } from '@angular/router';
import { filter, interval } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthFacade } from '../../../application/auth.facade';
import { UiState } from '../../../state/ui.state';
import { TraderAvatarComponent } from '../../../shared/components/trader-avatar/trader-avatar.component';
import { ToastContainerComponent } from '../../../shared/components/toast-container/toast-container.component';

interface NavItem {
  label: string;
  path:  string;
  icon:  string;
}

@Component({
  selector: 'app-dashboard-layout',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    RouterOutlet, RouterLink, RouterLinkActive,
    TraderAvatarComponent, ToastContainerComponent,
  ],
  template: `
    <div class="flex h-screen bg-bg-base overflow-hidden">

      <!-- Overlay para mobile -->
      @if (sidebarOpen()) {
        <div
          class="fixed inset-0 bg-black/60 backdrop-blur-sm z-40 lg:hidden"
          (click)="closeSidebar()"
          aria-hidden="true"
        ></div>
      }

      <!-- Sidebar -->
      <aside
        class="fixed lg:static inset-y-0 left-0 z-50 flex flex-col bg-bg-surface border-r border-bg-border transition-transform duration-300 lg:translate-x-0"
        [class.translate-x-0]="sidebarOpen()"
        [class.-translate-x-full]="!sidebarOpen()"
        [style.width.px]="260"
        role="navigation"
        aria-label="Menu principal"
      >
        <!-- Logo -->
        <div class="flex items-center gap-3 px-4 py-5 border-b border-bg-border">
          <div class="w-8 h-8 rounded-lg bg-gradient-brand flex items-center justify-center flex-shrink-0">
            <span class="text-white font-bold text-sm" aria-hidden="true">P</span>
          </div>
          <span class="text-base font-bold text-gradient-brand">PolyReader</span>
        </div>

        <!-- Nav items -->
        <nav class="flex-1 p-3 space-y-1 overflow-y-auto">
          @for (item of navItems; track item.path) {
            <a
              [routerLink]="item.path"
              routerLinkActive="nav-item-active"
              class="nav-item"
              (click)="closeSidebar()"
              [attr.aria-label]="item.label"
            >
              <span class="text-base" aria-hidden="true">{{ item.icon }}</span>
              <span>{{ item.label }}</span>
            </a>
          }
        </nav>

        <!-- User section -->
        <div class="p-3 border-t border-bg-border">
          @if (displayName()) {
            <div class="flex items-center gap-3 px-2 py-2">
              <app-trader-avatar
                [displayName]="displayName()"
                [walletAddress]="displayName()"
                size="sm"
              />
              <div class="flex-1 min-w-0">
                <p class="text-sm font-medium text-text-primary truncate">{{ displayName() }}</p>
                <p class="text-xs text-text-muted">Conta ativa</p>
              </div>
              <button
                class="btn-icon text-text-muted hover:text-loss"
                (click)="logout()"
                aria-label="Sair da conta"
                title="Logout"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                </svg>
              </button>
            </div>
          }
        </div>
      </aside>

      <!-- Main content -->
      <div class="flex-1 flex flex-col min-w-0 overflow-hidden">

        <!-- Topbar -->
        <header class="flex items-center justify-between px-4 lg:px-6 h-16 bg-bg-surface border-b border-bg-border flex-shrink-0">

          <!-- Mobile menu button -->
          <button
            class="btn-icon lg:hidden"
            (click)="toggleSidebar()"
            aria-label="Abrir menu"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"/>
            </svg>
          </button>

          <!-- Page title -->
          <h1 class="text-base font-semibold text-text-primary lg:ml-0 ml-3">{{ pageTitle() }}</h1>

          <!-- Right section -->
          <div class="flex items-center gap-3">
            <!-- AO VIVO indicator -->
            <div class="flex items-center gap-2 bg-bg-elevated px-3 py-1.5 rounded-full">
              <span class="live-dot" aria-hidden="true"></span>
              <span class="text-xs font-medium text-text-secondary font-mono">AO VIVO</span>
              <span class="text-xs text-text-muted font-mono">{{ liveTime() }}</span>
            </div>
          </div>
        </header>

        <!-- Page content -->
        <main class="flex-1 overflow-y-auto" id="main-content">
          <div class="p-4 lg:p-6 animate-fade-in">
            <router-outlet />
          </div>
        </main>
      </div>
    </div>

    <!-- Toast notifications -->
    <app-toast-container />
  `,
})
export class DashboardLayoutComponent implements OnInit, OnDestroy {
  private readonly authFacade = inject(AuthFacade);
  private readonly uiState    = inject(UiState);
  private readonly router     = inject(Router);

  readonly displayName = this.authFacade.displayName;
  readonly sidebarOpen = this.uiState.sidebarOpen;

  readonly liveTime  = signal('');
  readonly pageTitle = signal('Dashboard');

  readonly navItems: NavItem[] = [
    { label: 'Leaderboard',  path: '/dashboard/leaderboard',   icon: '🏆' },
    { label: 'Favoritos',    path: '/dashboard/favorites',     icon: '⭐' },
    { label: 'Oportunidades',path: '/dashboard/opportunities', icon: '📊' },
    { label: 'Mercados',     path: '/dashboard/markets',       icon: '🌐' },
  ];

  private readonly pageTitles: Record<string, string> = {
    leaderboard:   'Leaderboard',
    favorites:     'Favoritos',
    opportunities: 'Oportunidades',
    markets:       'Mercados',
    traders:       'Trader',
  };

  constructor() {
    // Live clock
    interval(1000)
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.liveTime.set(this.getTime()));

    // Page title from route
    this.router.events
      .pipe(
        filter(e => e instanceof NavigationEnd),
        takeUntilDestroyed()
      )
      .subscribe((e) => {
        const nav = e as NavigationEnd;
        const segment = nav.urlAfterRedirects.split('/').pop() ?? '';
        const key     = Object.keys(this.pageTitles).find(k => segment.includes(k)) ?? 'leaderboard';
        this.pageTitle.set(this.pageTitles[key]);
      });
  }

  ngOnInit(): void {
    this.liveTime.set(this.getTime());
    this.authFacade.initializeFromStorage();
  }

  ngOnDestroy(): void {}

  toggleSidebar(): void { this.uiState.toggleSidebar(); }
  closeSidebar():  void { this.uiState.closeSidebar(); }

  logout(): void {
    this.authFacade.logout();
  }

  private getTime(): string {
    return new Date().toLocaleTimeString('pt-BR', {
      hour:   '2-digit',
      minute: '2-digit',
      second: '2-digit',
    });
  }
}

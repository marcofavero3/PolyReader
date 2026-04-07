import { Injectable, signal, computed } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class UiState {
  private readonly _loadingCount = signal(0);
  private readonly _sidebarOpen  = signal(false);

  readonly isLoading    = computed(() => this._loadingCount() > 0);
  readonly loadingCount = this._loadingCount.asReadonly();
  readonly sidebarOpen  = this._sidebarOpen.asReadonly();

  incrementLoading(): void {
    this._loadingCount.update(n => n + 1);
  }

  decrementLoading(): void {
    this._loadingCount.update(n => Math.max(0, n - 1));
  }

  toggleSidebar(): void {
    this._sidebarOpen.update(open => !open);
  }

  openSidebar(): void {
    this._sidebarOpen.set(true);
  }

  closeSidebar(): void {
    this._sidebarOpen.set(false);
  }
}

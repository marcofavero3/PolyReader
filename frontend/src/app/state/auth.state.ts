import { Injectable, signal, computed } from '@angular/core';
import { User } from '../domain/models/user.model';

@Injectable({ providedIn: 'root' })
export class AuthState {
  private readonly _user         = signal<User | null>(null);
  private readonly _isLoading    = signal(false);
  private readonly _isRefreshing = signal(false);

  readonly user         = this._user.asReadonly();
  readonly isLoading    = this._isLoading.asReadonly();
  readonly isRefreshing = this._isRefreshing.asReadonly();

  readonly isAuthenticated = computed(() => this._user() !== null);
  readonly displayName     = computed(() => this._user()?.displayName ?? '');
  readonly userEmail       = computed(() => this._user()?.email ?? '');
  readonly isAdmin         = computed(() => this._user()?.role === 'ADMIN');

  setUser(user: User | null): void {
    this._user.set(user);
  }

  setLoading(loading: boolean): void {
    this._isLoading.set(loading);
  }

  setRefreshing(refreshing: boolean): void {
    this._isRefreshing.set(refreshing);
  }

  clearUser(): void {
    this._user.set(null);
  }
}

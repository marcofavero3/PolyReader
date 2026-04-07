import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, finalize, map, switchMap, tap } from 'rxjs';
import { AuthService, LoginRequest, RegisterRequest } from '../core/auth/auth.service';
import { TokenService } from '../core/auth/token.service';
import { UserRepository } from '../data/repositories/user.repository';
import { AuthState } from '../state/auth.state';
import { NotificationService } from '../core/services/notification.service';

@Injectable({ providedIn: 'root' })
export class AuthFacade {
  private readonly authService          = inject(AuthService);
  private readonly tokenService         = inject(TokenService);
  private readonly userRepository       = inject(UserRepository);
  private readonly authState            = inject(AuthState);
  private readonly router               = inject(Router);
  private readonly notificationService  = inject(NotificationService);

  // Estado público (delegado ao AuthState)
  readonly user            = this.authState.user;
  readonly isAuthenticated = this.authState.isAuthenticated;
  readonly isLoading       = this.authState.isLoading;
  readonly displayName     = this.authState.displayName;

  /**
   * Caso de Uso: Login
   * Chama AuthService → armazena tokens → carrega perfil → redireciona
   */
  login(request: LoginRequest): Observable<void> {
    this.authState.setLoading(true);

    return this.authService.login(request).pipe(
      switchMap(() => this.loadCurrentUser()),
      tap(() => this.router.navigate(['/dashboard'])),
      finalize(() => this.authState.setLoading(false))
    );
  }

  /**
   * Caso de Uso: Registro
   * Register → login automático → carrega perfil → redireciona
   */
  register(request: RegisterRequest): Observable<void> {
    this.authState.setLoading(true);

    return this.authService.register(request).pipe(
      switchMap(() => this.loadCurrentUser()),
      tap(() => {
        this.notificationService.showSuccess('Conta criada com sucesso! Bem-vindo ao PolyReader.');
        this.router.navigate(['/dashboard']);
      }),
      finalize(() => this.authState.setLoading(false))
    );
  }

  /**
   * Caso de Uso: Logout
   */
  logout(): void {
    this.authService.logout().subscribe({
      complete: () => this.clearSession(),
      error:    () => this.clearSession(), // clear mesmo se a API falhar
    });
  }

  /**
   * Caso de Uso: Refresh token
   * Chamado pelo authInterceptor automaticamente
   */
  refreshToken(): Observable<void> {
    return this.authService.refreshToken().pipe(
      switchMap(() => this.loadCurrentUser())
    );
  }

  /**
   * Inicialização: carrega usuário se há token válido no localStorage
   */
  initializeFromStorage(): void {
    if (this.tokenService.isTokenValid()) {
      this.loadCurrentUser().subscribe({
        error: () => this.clearSession(),
      });
    }
  }

  private loadCurrentUser(): Observable<void> {
    return this.userRepository.getMe().pipe(
      tap(user => this.authState.setUser(user)),
      map(() => undefined as void)
    );
  }

  private clearSession(): void {
    this.tokenService.clearTokens();
    this.authState.clearUser();
    this.router.navigate(['/auth/login']);
  }
}

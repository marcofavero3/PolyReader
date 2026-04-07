import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpRequest, HttpHandlerFn } from '@angular/common/http';
import { catchError, switchMap, throwError } from 'rxjs';
import { TokenService } from './token.service';
import { AuthService } from './auth.service';

let isRefreshing = false;

/**
 * Interceptor funcional que:
 * 1. Injeta Bearer token em todas as requisições autenticadas
 * 2. Intercepta 401 e tenta renovar o token automaticamente (apenas 1 vez)
 * 3. Em caso de falha no refresh → logout automático
 */
export const authInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const tokenService = inject(TokenService);
  const authService  = inject(AuthService);

  // Rotas públicas não precisam de token
  if (isAuthRoute(req.url)) {
    return next(req);
  }

  const token = tokenService.getAccessToken();
  const authReq = token ? addAuthHeader(req, token) : req;

  return next(authReq).pipe(
    catchError(error => {
      if (error.status === 401 && !isRefreshing && token) {
        isRefreshing = true;

        return authService.refreshToken().pipe(
          switchMap(() => {
            isRefreshing = false;
            const newToken = tokenService.getAccessToken();
            return next(addAuthHeader(req, newToken ?? ''));
          }),
          catchError(refreshError => {
            isRefreshing = false;
            tokenService.clearTokens();
            window.location.href = '/auth/login';
            return throwError(() => refreshError);
          })
        );
      }
      return throwError(() => error);
    })
  );
};

function addAuthHeader(req: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
  return req.clone({
    headers: req.headers.set('Authorization', `Bearer ${token}`)
  });
}

function isAuthRoute(url: string): boolean {
  return url.includes('/auth/login')
    || url.includes('/auth/register')
    || url.includes('/auth/refresh');
}

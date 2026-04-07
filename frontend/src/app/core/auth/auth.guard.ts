import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { TokenService } from './token.service';

/**
 * Protege rotas autenticadas.
 * Se não há token válido → redireciona para /auth/login
 */
export const authGuard: CanActivateFn = () => {
  const tokenService = inject(TokenService);
  const router       = inject(Router);

  return tokenService.isTokenValid()
    ? true
    : router.createUrlTree(['/auth/login']);
};

/**
 * Protege rotas públicas (login, register, landing).
 * Se já está autenticado → redireciona para /dashboard
 */
export const publicGuard: CanActivateFn = () => {
  const tokenService = inject(TokenService);
  const router       = inject(Router);

  return tokenService.isTokenValid()
    ? router.createUrlTree(['/dashboard'])
    : true;
};

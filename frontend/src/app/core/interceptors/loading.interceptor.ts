import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { finalize } from 'rxjs';
import { UiState } from '../../state/ui.state';

/**
 * Interceptor de loading global.
 * Incrementa/decrementa um contador de requisições em andamento.
 * UiState.loadingCount > 0 → exibe spinner global.
 */
export const loadingInterceptor: HttpInterceptorFn = (req, next) => {
  const uiState = inject(UiState);

  // Ignorar requisições de refresh (são transparentes ao usuário)
  if (req.url.includes('/auth/refresh')) {
    return next(req);
  }

  uiState.incrementLoading();

  return next(req).pipe(
    finalize(() => uiState.decrementLoading())
  );
};

import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { NotificationService } from '../services/notification.service';

/**
 * Interceptor global de erros HTTP.
 * Trata os status codes com mensagens em português e ações apropriadas.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router              = inject(Router);
  const notificationService = inject(NotificationService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // Rota de refresh não deve disparar notificações (será tratada no authInterceptor)
      if (req.url.includes('/auth/refresh')) {
        return throwError(() => error);
      }

      const message = resolveErrorMessage(error);

      if (error.status === 401) {
        router.navigate(['/auth/login']);
      } else if (error.status !== 0) {
        // 0 = falha de rede (sem internet) — não exibir toast duplicado
        notificationService.showError(message);
      }

      return throwError(() => error);
    })
  );
};

function resolveErrorMessage(error: HttpErrorResponse): string {
  switch (error.status) {
    case 400:
      return extractValidationMessage(error) ?? 'Dados inválidos. Verifique os campos.';
    case 401:
      return 'Sessão expirada. Faça login novamente.';
    case 403:
      return 'Sem permissão para acessar este recurso.';
    case 404:
      return 'Recurso não encontrado.';
    case 429: {
      const retryAfter = error.headers.get('Retry-After');
      return retryAfter
        ? `Muitas tentativas. Aguarde ${retryAfter} segundos.`
        : 'Muitas tentativas. Tente novamente em breve.';
    }
    case 503:
      return 'Serviço temporariamente indisponível. Tente novamente em breve.';
    case 0:
      return 'Sem conexão com o servidor.';
    default:
      return 'Erro inesperado. Tente novamente.';
  }
}

function extractValidationMessage(error: HttpErrorResponse): string | null {
  const body = error.error as Record<string, unknown> | null;
  if (!body) return null;

  if (typeof body['message'] === 'string') return body['message'];
  if (typeof body['error'] === 'string') return body['error'];

  return null;
}

import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withViewTransitions } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { authInterceptor } from './core/auth/auth.interceptor';
import { errorInterceptor } from './core/interceptors/error.interceptor';
import { loadingInterceptor } from './core/interceptors/loading.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),

    // Router com View Transitions API para animações suaves entre rotas
    provideRouter(routes, withViewTransitions()),

    // HTTP Client com interceptors na ordem correta:
    // 1. loadingInterceptor → incrementa contador
    // 2. authInterceptor    → injeta token e faz refresh automático
    // 3. errorInterceptor   → trata erros globalmente
    provideHttpClient(
      withInterceptors([
        loadingInterceptor,
        authInterceptor,
        errorInterceptor,
      ])
    ),
  ],
};

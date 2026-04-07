import { Routes } from '@angular/router';
import { authGuard, publicGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  // Landing page (pública — redireciona para /dashboard se já logado)
  {
    path: '',
    loadComponent: () =>
      import('./features/landing/landing.component').then(m => m.LandingComponent),
    canActivate: [publicGuard],
  },

  // Auth routes (públicas)
  {
    path: 'auth',
    canActivate: [publicGuard],
    children: [
      {
        path: 'login',
        loadComponent: () =>
          import('./features/auth/login/login.component').then(m => m.LoginComponent),
      },
      {
        path: 'register',
        loadComponent: () =>
          import('./features/auth/register/register.component').then(m => m.RegisterComponent),
      },
      { path: '', redirectTo: 'login', pathMatch: 'full' },
    ],
  },

  // Dashboard (autenticado)
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/layout/dashboard-layout.component').then(
        m => m.DashboardLayoutComponent
      ),
    children: [
      { path: '', redirectTo: 'leaderboard', pathMatch: 'full' },
      {
        path: 'leaderboard',
        loadComponent: () =>
          import('./features/dashboard/leaderboard/leaderboard.component').then(
            m => m.LeaderboardComponent
          ),
      },
      {
        path: 'traders/:walletAddress',
        loadComponent: () =>
          import('./features/dashboard/trader-detail/trader-detail.component').then(
            m => m.TraderDetailComponent
          ),
      },
      {
        path: 'favorites',
        loadComponent: () =>
          import('./features/dashboard/favorites/favorites.component').then(
            m => m.FavoritesComponent
          ),
      },
      {
        path: 'opportunities',
        loadComponent: () =>
          import('./features/dashboard/opportunities/opportunities.component').then(
            m => m.OpportunitiesComponent
          ),
      },
      {
        path: 'markets',
        loadComponent: () =>
          import('./features/dashboard/markets/markets.component').then(
            m => m.MarketsComponent
          ),
      },
    ],
  },

  // Wildcard — redireciona para dashboard
  { path: '**', redirectTo: '/dashboard' },
];

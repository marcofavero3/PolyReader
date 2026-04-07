import { Component, ChangeDetectionStrategy } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-landing',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterLink],
  template: `
    <div class="min-h-screen bg-bg-base">

      <!-- Header -->
      <header class="sticky top-0 z-50 bg-bg-base/80 backdrop-blur-md border-b border-bg-border">
        <div class="max-w-6xl mx-auto px-4 lg:px-6 h-16 flex items-center justify-between">
          <div class="flex items-center gap-2">
            <div class="w-8 h-8 rounded-lg bg-gradient-brand flex items-center justify-center">
              <span class="text-white font-bold text-sm" aria-hidden="true">P</span>
            </div>
            <span class="text-lg font-bold text-gradient-brand">PolyReader</span>
          </div>
          <nav class="flex items-center gap-2" aria-label="Navegação principal">
            <a routerLink="/auth/login" class="btn-ghost text-sm">Entrar</a>
            <a routerLink="/auth/register" class="btn-primary text-sm">Criar conta</a>
          </nav>
        </div>
      </header>

      <!-- Hero -->
      <section class="max-w-6xl mx-auto px-4 lg:px-6 pt-24 pb-20 text-center">
        <div class="inline-flex items-center gap-2 bg-brand/10 border border-brand/20 rounded-full px-4 py-1.5 text-sm text-brand mb-8">
          <span class="live-dot"></span>
          Dados em tempo real do Polymarket
        </div>

        <h1 class="text-4xl lg:text-6xl font-black text-text-primary mb-6 leading-tight">
          Acompanhe onde o<br />
          <span class="text-gradient-brand">smart money</span> aposta
        </h1>

        <p class="text-lg text-text-secondary max-w-2xl mx-auto mb-10 leading-relaxed">
          Rastreie os melhores traders do Polymarket, monitore posições em tempo real
          e descubra oportunidades geradas pelo nosso motor de scoring inteligente.
        </p>

        <div class="flex flex-wrap gap-4 justify-center">
          <a routerLink="/auth/register" class="btn-primary text-base px-8 py-3">
            Começar grátis →
          </a>
          <a routerLink="/auth/login" class="btn-secondary text-base px-8 py-3">
            Já tenho conta
          </a>
        </div>
      </section>

      <!-- Stats section -->
      <section class="max-w-6xl mx-auto px-4 lg:px-6 py-16" aria-label="Estatísticas da plataforma">
        <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
          @for (stat of stats; track stat.label) {
            <div class="card text-center">
              <p class="text-3xl font-black font-mono text-gradient-brand">{{ stat.value }}</p>
              <p class="text-sm text-text-muted mt-1">{{ stat.label }}</p>
            </div>
          }
        </div>
      </section>

      <!-- Features section -->
      <section class="max-w-6xl mx-auto px-4 lg:px-6 py-16" aria-label="Funcionalidades">
        <h2 class="text-3xl font-bold text-text-primary text-center mb-12">
          Tudo que você precisa para vencer
        </h2>
        <div class="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
          @for (feature of features; track feature.title) {
            <div class="card group hover:border-brand/40">
              <div class="text-3xl mb-4" aria-hidden="true">{{ feature.icon }}</div>
              <h3 class="text-base font-semibold text-text-primary mb-2">{{ feature.title }}</h3>
              <p class="text-sm text-text-muted leading-relaxed">{{ feature.description }}</p>
            </div>
          }
        </div>
      </section>

      <!-- How it works -->
      <section class="max-w-6xl mx-auto px-4 lg:px-6 py-16" aria-label="Como funciona">
        <h2 class="text-3xl font-bold text-text-primary text-center mb-12">Como funciona</h2>
        <div class="grid md:grid-cols-4 gap-6">
          @for (step of steps; track step.number) {
            <div class="text-center">
              <div class="w-10 h-10 rounded-full bg-brand/15 border border-brand/30 flex items-center justify-center mx-auto mb-4">
                <span class="text-brand font-bold">{{ step.number }}</span>
              </div>
              <h3 class="text-sm font-semibold text-text-primary mb-2">{{ step.title }}</h3>
              <p class="text-xs text-text-muted">{{ step.description }}</p>
            </div>
          }
        </div>
      </section>

      <!-- CTA final -->
      <section class="max-w-6xl mx-auto px-4 lg:px-6 py-20 text-center">
        <div class="card-elevated p-12 rounded-2xl border border-brand/20 bg-gradient-to-br from-brand/5 to-transparent">
          <h2 class="text-3xl lg:text-4xl font-black text-text-primary mb-4">
            Pronto para copiar os melhores?
          </h2>
          <p class="text-text-muted mb-8">Crie sua conta gratuitamente e comece hoje.</p>
          <a routerLink="/auth/register" class="btn-primary text-lg px-10 py-4">
            Criar conta grátis
          </a>
        </div>
      </section>

      <!-- Footer -->
      <footer class="border-t border-bg-border py-8" role="contentinfo">
        <div class="max-w-6xl mx-auto px-4 lg:px-6 flex flex-col md:flex-row items-center justify-between gap-4">
          <div class="flex items-center gap-2">
            <div class="w-6 h-6 rounded bg-gradient-brand flex items-center justify-center">
              <span class="text-white text-xs font-bold">P</span>
            </div>
            <span class="text-sm font-medium text-text-secondary">PolyReader</span>
          </div>
          <p class="text-xs text-text-muted text-center">
            © 2025 PolyReader. Dados fornecidos pelo Polymarket. Não é consultoria financeira.
          </p>
        </div>
      </footer>
    </div>
  `,
})
export class LandingComponent {
  readonly stats = [
    { value: '500+',  label: 'Traders rastreados' },
    { value: '$2B+',  label: 'Volume monitorado' },
    { value: '98%',   label: 'Uptime da plataforma' },
    { value: '10k+',  label: 'Mercados ativos' },
  ];

  readonly features = [
    {
      icon: '🏆',
      title: 'Leaderboard em tempo real',
      description: 'Veja os traders com maior ROI e lucro, filtrados por período e categoria.',
    },
    {
      icon: '⭐',
      title: 'Monitorar favoritos',
      description: 'Favorite traders e veja todas as posições abertas deles em um único lugar.',
    },
    {
      icon: '📊',
      title: 'Motor de scoring',
      description: 'Oportunidades calculadas com 5 critérios: volume, liquidez, spread, tendência e smart money.',
    },
    {
      icon: '🔍',
      title: 'Análise de posições',
      description: 'Veja exatamente onde cada trader está posicionado, com confiança e ROI atual.',
    },
    {
      icon: '🌐',
      title: 'Todos os mercados',
      description: 'Explore o catálogo completo de mercados do Polymarket com filtros avançados.',
    },
    {
      icon: '⚡',
      title: 'Dados atualizados',
      description: 'Sincronização automática com a API do Polymarket para dados sempre frescos.',
    },
  ];

  readonly steps = [
    { number: '1', title: 'Crie sua conta',        description: 'Registro gratuito em menos de 1 minuto.' },
    { number: '2', title: 'Explore o leaderboard', description: 'Veja quem está ganhando mais no Polymarket.' },
    { number: '3', title: 'Favorite traders',       description: 'Acompanhe as posições dos melhores.' },
    { number: '4', title: 'Copie oportunidades',    description: 'Use o motor de scoring para encontrar apostas.' },
  ];
}

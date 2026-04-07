import { Component, Input, Output, EventEmitter, ChangeDetectionStrategy } from '@angular/core';

@Component({
  selector: 'app-error-state',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex flex-col items-center justify-center py-16 text-center animate-fade-in">
      <div class="w-14 h-14 rounded-full bg-loss/10 flex items-center justify-center mb-4">
        <svg class="w-7 h-7 text-loss" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
        </svg>
      </div>
      <h3 class="text-lg font-semibold text-text-primary mb-2">{{ title }}</h3>
      <p class="text-text-muted text-sm max-w-xs mb-6">{{ message }}</p>
      <button
        class="btn-secondary flex items-center gap-2"
        (click)="retry.emit()"
        aria-label="Tentar novamente"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"/>
        </svg>
        Tentar novamente
      </button>
    </div>
  `,
})
export class ErrorStateComponent {
  @Input() title   = 'Algo deu errado';
  @Input() message = 'Ocorreu um erro ao carregar os dados.';

  @Output() retry = new EventEmitter<void>();
}

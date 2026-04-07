import { Component, Input, Output, EventEmitter, ChangeDetectionStrategy } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex flex-col items-center justify-center py-16 text-center animate-fade-in">
      <div class="text-5xl mb-4" role="img" [attr.aria-label]="icon">{{ icon }}</div>
      <h3 class="text-lg font-semibold text-text-primary mb-2">{{ title }}</h3>
      <p class="text-text-muted text-sm max-w-xs">{{ description }}</p>
      @if (actionLabel) {
        <button
          class="btn-primary mt-6"
          (click)="action.emit()"
          [attr.aria-label]="actionLabel"
        >
          {{ actionLabel }}
        </button>
      }
    </div>
  `,
})
export class EmptyStateComponent {
  @Input() icon        = '📭';
  @Input() title       = 'Nada aqui ainda';
  @Input() description = 'Não encontramos nenhum item para exibir.';
  @Input() actionLabel?: string;

  @Output() action = new EventEmitter<void>();
}

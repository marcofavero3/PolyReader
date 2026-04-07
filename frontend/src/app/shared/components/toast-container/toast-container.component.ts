import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { NotificationService, Notification } from '../../../core/services/notification.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div
      class="fixed bottom-4 right-4 z-50 flex flex-col gap-2 max-w-sm w-full"
      aria-live="polite"
      aria-label="Notificações"
    >
      @for (notification of notifications(); track notification.id) {
        <div
          class="flex items-start gap-3 p-4 rounded-lg border shadow-card-hover animate-slide-up"
          [class]="toastClasses(notification)"
          role="alert"
        >
          <span class="text-lg flex-shrink-0" aria-hidden="true">{{ icon(notification) }}</span>
          <p class="text-sm flex-1 leading-snug">{{ notification.message }}</p>
          <button
            class="text-current opacity-60 hover:opacity-100 transition-opacity flex-shrink-0"
            (click)="dismiss(notification.id)"
            aria-label="Fechar notificação"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastContainerComponent {
  private readonly notificationService = inject(NotificationService);
  readonly notifications = this.notificationService.notifications;

  dismiss(id: string): void {
    this.notificationService.dismiss(id);
  }

  icon(n: Notification): string {
    const icons: Record<string, string> = {
      success: '✅', error: '❌', info: 'ℹ️', warning: '⚠️',
    };
    return icons[n.type] ?? 'ℹ️';
  }

  toastClasses(n: Notification): string {
    const base = 'bg-bg-surface border-bg-border text-text-primary';
    const map: Record<string, string> = {
      success: 'border-profit/30 bg-profit/5',
      error:   'border-loss/30 bg-loss/5',
      info:    'border-brand/30 bg-brand/5',
      warning: 'border-medium/30 bg-medium/5',
    };
    return map[n.type] ?? base;
  }
}

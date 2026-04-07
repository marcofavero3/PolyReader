import { Injectable, signal, computed } from '@angular/core';

export type NotificationType = 'success' | 'error' | 'info' | 'warning';

export interface Notification {
  id: string;
  type: NotificationType;
  message: string;
  duration: number;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly _notifications = signal<Notification[]>([]);

  readonly notifications = this._notifications.asReadonly();
  readonly hasNotifications = computed(() => this._notifications().length > 0);

  showSuccess(message: string, duration = 4000): void {
    this.push({ type: 'success', message, duration });
  }

  showError(message: string, duration = 6000): void {
    this.push({ type: 'error', message, duration });
  }

  showInfo(message: string, duration = 4000): void {
    this.push({ type: 'info', message, duration });
  }

  showWarning(message: string, duration = 5000): void {
    this.push({ type: 'warning', message, duration });
  }

  dismiss(id: string): void {
    this._notifications.update(list => list.filter(n => n.id !== id));
  }

  private push(data: Omit<Notification, 'id'>): void {
    const id = crypto.randomUUID();
    this._notifications.update(list => [...list, { ...data, id }]);

    setTimeout(() => this.dismiss(id), data.duration);
  }
}

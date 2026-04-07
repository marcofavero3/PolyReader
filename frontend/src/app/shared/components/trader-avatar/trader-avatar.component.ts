import { Component, Input, ChangeDetectionStrategy } from '@angular/core';

type AvatarSize = 'sm' | 'md' | 'lg' | 'xl';

@Component({
  selector: 'app-trader-avatar',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div
      class="flex items-center justify-center rounded-full font-bold select-none flex-shrink-0"
      [class]="sizeClasses"
      [style.background-color]="bgColor"
      [style.color]="textColor"
      [attr.aria-label]="displayName + ' avatar'"
      role="img"
    >
      {{ initial }}
    </div>
  `,
})
export class TraderAvatarComponent {
  @Input({ required: true }) displayName!: string;
  @Input({ required: true }) walletAddress!: string;
  @Input() size: AvatarSize = 'md';

  get initial(): string {
    return (this.displayName?.charAt(0) ?? '?').toUpperCase();
  }

  get bgColor(): string {
    return TraderAvatarComponent.generateColor(this.walletAddress);
  }

  get textColor(): string {
    return '#ffffff';
  }

  get sizeClasses(): string {
    const sizes: Record<AvatarSize, string> = {
      sm:  'w-7 h-7 text-xs',
      md:  'w-9 h-9 text-sm',
      lg:  'w-12 h-12 text-base',
      xl:  'w-16 h-16 text-xl',
    };
    return sizes[this.size];
  }

  /**
   * Gera cor determinística a partir do walletAddress via hash simples.
   * A mesma wallet SEMPRE terá a mesma cor.
   */
  static generateColor(wallet: string): string {
    const colors = [
      '#6c63ff', '#8b5cf6', '#a855f7', '#ec4899',
      '#f97316', '#eab308', '#22c55e', '#14b8a6',
      '#3b82f6', '#06b6d4', '#ef4444', '#f59e0b',
    ];

    let hash = 0;
    for (let i = 0; i < wallet.length; i++) {
      hash = wallet.charCodeAt(i) + ((hash << 5) - hash);
    }
    return colors[Math.abs(hash) % colors.length];
  }
}

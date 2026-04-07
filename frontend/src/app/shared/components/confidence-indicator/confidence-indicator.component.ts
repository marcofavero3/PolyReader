import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { ConfidenceLevel } from '../../../domain/enums/confidence.enum';

@Component({
  selector: 'app-confidence-indicator',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex items-center gap-1.5" [attr.aria-label]="ariaLabel">
      @for (bar of bars; track bar.index) {
        <span
          class="block w-1.5 rounded-sm transition-colors duration-200"
          [style.height.px]="bar.height"
          [class.bg-high]="isHigh && bar.active"
          [class.bg-medium]="isMedium && bar.active"
          [class.bg-low]="isLow && bar.active"
          [class.bg-bg-border]="!bar.active"
        ></span>
      }
      @if (showLabel) {
        <span class="text-xs ml-1" [class]="labelClass">{{ label }}</span>
      }
    </div>
  `,
})
export class ConfidenceIndicatorComponent {
  @Input({ required: true }) level!: ConfidenceLevel;
  @Input() showLabel = false;

  get bars(): Array<{ index: number; height: number; active: boolean }> {
    const filledCount = this.level === 'HIGH' ? 3 : this.level === 'MEDIUM' ? 2 : 1;
    return [
      { index: 0, height: 8,  active: filledCount >= 1 },
      { index: 1, height: 12, active: filledCount >= 2 },
      { index: 2, height: 16, active: filledCount >= 3 },
    ];
  }

  get isHigh():   boolean { return this.level === 'HIGH'; }
  get isMedium(): boolean { return this.level === 'MEDIUM'; }
  get isLow():    boolean { return this.level === 'LOW'; }

  get label(): string {
    return this.level === 'HIGH' ? 'Alta' : this.level === 'MEDIUM' ? 'Média' : 'Baixa';
  }

  get labelClass(): string {
    return this.level === 'HIGH'
      ? 'text-high'
      : this.level === 'MEDIUM'
        ? 'text-medium'
        : 'text-low';
  }

  get ariaLabel(): string {
    return `Confiança ${this.label}`;
  }
}

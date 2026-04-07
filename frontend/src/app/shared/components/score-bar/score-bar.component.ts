import { Component, Input, ChangeDetectionStrategy } from '@angular/core';

@Component({
  selector: 'app-score-bar',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="w-full" [attr.aria-label]="'Score: ' + score">
      @if (showLabel) {
        <div class="flex justify-between items-center mb-1">
          <span class="text-xs text-text-muted">{{ label }}</span>
          <span class="text-sm font-bold font-mono" [class]="scoreTextClass">{{ score }}</span>
        </div>
      }
      <div
        class="w-full bg-bg-elevated rounded-full overflow-hidden"
        [style.height.px]="height"
        role="progressbar"
        [attr.aria-valuenow]="score"
        aria-valuemin="0"
        aria-valuemax="100"
      >
        <div
          class="h-full rounded-full transition-all duration-500"
          [style.width.%]="score"
          [class]="barColorClass"
        ></div>
      </div>
    </div>
  `,
})
export class ScoreBarComponent {
  @Input({ required: true }) score!: number;
  @Input() showLabel = false;
  @Input() label = 'Score';
  @Input() height = 6;

  get scoreTextClass(): string {
    if (this.score >= 70) return 'text-profit';
    if (this.score >= 40) return 'text-medium';
    return 'text-loss';
  }

  get barColorClass(): string {
    if (this.score >= 70) return 'bg-profit';
    if (this.score >= 40) return 'bg-medium';
    return 'bg-loss';
  }
}

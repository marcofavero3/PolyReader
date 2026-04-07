import { Component, Input, ChangeDetectionStrategy } from '@angular/core';

export type SkeletonVariant = 'trader-card' | 'opportunity-card' | 'market-card' | 'position-row' | 'text';

@Component({
  selector: 'app-loading-skeleton',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @for (i of items; track i) {
      @switch (variant) {
        @case ('trader-card') {
          <div class="card flex items-center gap-4 mb-3">
            <div class="skeleton w-5 h-5 rounded"></div>
            <div class="skeleton w-9 h-9 rounded-full flex-shrink-0"></div>
            <div class="flex-1 space-y-2">
              <div class="skeleton h-4 w-32 rounded"></div>
              <div class="skeleton h-3 w-24 rounded"></div>
            </div>
            <div class="hidden md:flex gap-6">
              <div class="space-y-1 text-right">
                <div class="skeleton h-4 w-20 rounded"></div>
                <div class="skeleton h-3 w-12 rounded ml-auto"></div>
              </div>
              <div class="space-y-1 text-right">
                <div class="skeleton h-4 w-16 rounded"></div>
                <div class="skeleton h-3 w-10 rounded ml-auto"></div>
              </div>
            </div>
            <div class="skeleton w-8 h-8 rounded-lg flex-shrink-0"></div>
          </div>
        }
        @case ('opportunity-card') {
          <div class="card mb-4">
            <div class="flex gap-2 mb-3">
              <div class="skeleton h-5 w-16 rounded-full"></div>
              <div class="skeleton h-5 w-12 rounded-full"></div>
            </div>
            <div class="skeleton h-5 w-full rounded mb-1"></div>
            <div class="skeleton h-5 w-3/4 rounded mb-4"></div>
            <div class="flex items-center gap-3 mb-4">
              <div class="skeleton h-10 w-10 rounded"></div>
              <div class="flex-1 space-y-2">
                <div class="skeleton h-2 w-full rounded-full"></div>
                <div class="skeleton h-2 w-full rounded-full"></div>
                <div class="skeleton h-2 w-3/4 rounded-full"></div>
              </div>
            </div>
            <div class="skeleton h-3 w-full rounded mb-1"></div>
            <div class="skeleton h-3 w-5/6 rounded"></div>
          </div>
        }
        @case ('market-card') {
          <div class="card mb-3">
            <div class="skeleton h-4 w-full rounded mb-1"></div>
            <div class="skeleton h-4 w-2/3 rounded mb-3"></div>
            <div class="flex gap-2 mb-3">
              <div class="skeleton h-6 w-20 rounded"></div>
              <div class="skeleton h-6 w-20 rounded"></div>
            </div>
            <div class="flex gap-4">
              <div class="skeleton h-3 w-16 rounded"></div>
              <div class="skeleton h-3 w-16 rounded"></div>
              <div class="skeleton h-3 w-16 rounded"></div>
            </div>
          </div>
        }
        @case ('position-row') {
          <div class="flex items-center gap-4 py-3 border-b border-bg-border">
            <div class="skeleton h-3 w-20 rounded"></div>
            <div class="skeleton h-3 flex-1 rounded"></div>
            <div class="skeleton h-5 w-10 rounded-full"></div>
            <div class="skeleton h-3 w-12 rounded"></div>
            <div class="skeleton h-3 w-12 rounded"></div>
            <div class="skeleton h-3 w-16 rounded"></div>
          </div>
        }
        @default {
          <div class="skeleton h-4 w-full rounded mb-2"></div>
        }
      }
    }
  `,
})
export class LoadingSkeletonComponent {
  @Input() variant: SkeletonVariant = 'trader-card';
  @Input() count = 5;

  get items(): number[] {
    return Array.from({ length: this.count }, (_, i) => i);
  }
}

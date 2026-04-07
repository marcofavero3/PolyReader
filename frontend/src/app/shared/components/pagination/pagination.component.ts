import { Component, Input, Output, EventEmitter, ChangeDetectionStrategy, computed, signal } from '@angular/core';

@Component({
  selector: 'app-pagination',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (totalPages > 1) {
      <nav class="flex items-center justify-between mt-6" aria-label="Paginação">
        <p class="text-sm text-text-muted">
          Página {{ currentPage + 1 }} de {{ totalPages }}
          <span class="ml-2 text-text-muted/60">({{ totalElements }} itens)</span>
        </p>
        <div class="flex items-center gap-1">
          <button
            class="btn-icon"
            [disabled]="currentPage === 0"
            (click)="onPageChange(0)"
            aria-label="Primeira página"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 19l-7-7 7-7m8 14l-7-7 7-7"/>
            </svg>
          </button>
          <button
            class="btn-icon"
            [disabled]="currentPage === 0"
            (click)="onPageChange(currentPage - 1)"
            aria-label="Página anterior"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
            </svg>
          </button>

          @for (page of visiblePages; track page) {
            @if (page === -1) {
              <span class="px-2 text-text-muted">…</span>
            } @else {
              <button
                class="w-8 h-8 rounded-md text-sm font-medium transition-colors"
                [class.bg-brand]="page === currentPage"
                [class.text-white]="page === currentPage"
                [class.btn-ghost]="page !== currentPage"
                (click)="onPageChange(page)"
                [attr.aria-label]="'Página ' + (page + 1)"
                [attr.aria-current]="page === currentPage ? 'page' : null"
              >
                {{ page + 1 }}
              </button>
            }
          }

          <button
            class="btn-icon"
            [disabled]="currentPage === totalPages - 1"
            (click)="onPageChange(currentPage + 1)"
            aria-label="Próxima página"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/>
            </svg>
          </button>
          <button
            class="btn-icon"
            [disabled]="currentPage === totalPages - 1"
            (click)="onPageChange(totalPages - 1)"
            aria-label="Última página"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 5l7 7-7 7M5 5l7 7-7 7"/>
            </svg>
          </button>
        </div>
      </nav>
    }
  `,
})
export class PaginationComponent {
  @Input({ required: true }) currentPage!: number;
  @Input({ required: true }) totalPages!: number;
  @Input() totalElements = 0;

  @Output() pageChange = new EventEmitter<number>();

  get visiblePages(): number[] {
    const range: number[] = [];
    const total = this.totalPages;
    const current = this.currentPage;

    if (total <= 7) {
      return Array.from({ length: total }, (_, i) => i);
    }

    range.push(0);
    if (current > 3) range.push(-1);

    const start = Math.max(1, current - 1);
    const end   = Math.min(total - 2, current + 1);
    for (let i = start; i <= end; i++) range.push(i);

    if (current < total - 4) range.push(-1);
    range.push(total - 1);

    return range;
  }

  onPageChange(page: number): void {
    if (page >= 0 && page < this.totalPages && page !== this.currentPage) {
      this.pageChange.emit(page);
    }
  }
}

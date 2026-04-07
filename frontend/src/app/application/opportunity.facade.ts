import { Injectable, inject } from '@angular/core';
import { finalize } from 'rxjs';
import { OpportunityRepository } from '../data/repositories/opportunity.repository';
import { OpportunityState } from '../state/opportunity.state';
import { OpportunityFilters } from '../domain/models/bet-opportunity.model';
import { NotificationService } from '../core/services/notification.service';

@Injectable({ providedIn: 'root' })
export class OpportunityFacade {
  private readonly opportunityRepository = inject(OpportunityRepository);
  private readonly opportunityState      = inject(OpportunityState);
  private readonly notificationService   = inject(NotificationService);

  readonly opportunities    = this.opportunityState.opportunities;
  readonly isLoading        = this.opportunityState.isLoading;
  readonly error            = this.opportunityState.error;
  readonly filters          = this.opportunityState.filters;
  readonly hasOpportunities = this.opportunityState.hasOpportunities;
  readonly totalElements    = this.opportunityState.totalElements;
  readonly totalPages       = this.opportunityState.totalPages;
  readonly hasHighScore     = this.opportunityState.hasHighScore;

  loadOpportunities(): void {
    this.opportunityState.setLoading(true);
    this.opportunityState.setError(null);

    const filters = this.opportunityState.filters();

    this.opportunityRepository.getBest(filters).pipe(
      finalize(() => this.opportunityState.setLoading(false))
    ).subscribe({
      next: page => {
        this.opportunityState.setOpportunities(page.content);
        this.opportunityState.setPagination(page.totalElements, page.totalPages);
      },
      error: () => {
        this.opportunityState.setError('Erro ao carregar oportunidades.');
      },
    });
  }

  updateFilters(partial: Partial<OpportunityFilters>): void {
    this.opportunityState.updateFilters(partial);
    this.loadOpportunities();
  }

  changePage(page: number): void {
    this.opportunityState.setPage(page);
    this.loadOpportunities();
  }
}

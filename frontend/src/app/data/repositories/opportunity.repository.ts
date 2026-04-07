import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { BetOpportunity, OpportunityFilters } from '../../domain/models/bet-opportunity.model';
import { BetOpportunityDTO, PageDTO } from '../dto/api.dto';
import { OpportunityMapper } from '../mappers/opportunity.mapper';
import { PageResponse } from '../../domain/models/market.model';
import { mapPage } from '../mappers/trader.mapper';

@Injectable({ providedIn: 'root' })
export class OpportunityRepository {
  private readonly http = inject(HttpClient);
  private readonly url  = `${environment.apiUrl}/opportunities`;

  /**
   * GET /api/v1/opportunities/best?minScore=50&category=POLITICS&page=0&size=20
   */
  getBest(filters: OpportunityFilters): Observable<PageResponse<BetOpportunity>> {
    let params = new HttpParams()
      .set('minScore', filters.minScore)
      .set('page',     filters.page)
      .set('size',     filters.size);

    if (filters.category) {
      params = params.set('category', filters.category);
    }

    if (filters.side !== 'ALL') {
      params = params.set('side', filters.side);
    }

    if (filters.minVolume !== null) {
      params = params.set('minVolume', filters.minVolume);
    }

    return this.http
      .get<PageDTO<BetOpportunityDTO>>(`${this.url}/best`, { params })
      .pipe(map(page => mapPage(page, OpportunityMapper.toDomain)));
  }
}

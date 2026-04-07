import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Market, PageResponse } from '../../domain/models/market.model';
import { MarketDTO, PageDTO } from '../dto/api.dto';
import { TraderMapper } from '../mappers/trader.mapper';
import { mapPage } from '../mappers/trader.mapper';
import { Category } from '../../domain/enums/category.enum';

export interface MarketFilters {
  category?: Category | null;
  active?:   boolean;
  resolved?: boolean;
  query?:    string;
  sort?:     'volume' | 'liquidity' | 'endDate';
  page?:     number;
  size?:     number;
}

@Injectable({ providedIn: 'root' })
export class MarketRepository {
  private readonly http = inject(HttpClient);
  private readonly url  = `${environment.apiUrl}/markets`;

  /**
   * GET /api/v1/markets?category=CRYPTO
   */
  getMarkets(filters: MarketFilters = {}): Observable<PageResponse<Market>> {
    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 20);

    if (filters.category) params = params.set('category', filters.category);
    if (filters.active   !== undefined) params = params.set('active',   filters.active);
    if (filters.resolved !== undefined) params = params.set('resolved', filters.resolved);
    if (filters.query)    params = params.set('query',    filters.query);
    if (filters.sort)     params = params.set('sort',     filters.sort);

    return this.http
      .get<PageDTO<MarketDTO>>(this.url, { params })
      .pipe(map(page => mapPage(page, TraderMapper.marketToDomain)));
  }

  /**
   * GET /api/v1/markets/top?limit=20
   */
  getTopMarkets(limit = 20): Observable<Market[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http
      .get<MarketDTO[]>(`${this.url}/top`, { params })
      .pipe(map(dtos => dtos.map(TraderMapper.marketToDomain)));
  }
}

import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Trader, TraderDetail } from '../../domain/models/trader.model';
import { TraderDTO, TraderPositionDTO } from '../dto/api.dto';
import { TraderMapper } from '../mappers/trader.mapper';
import { LeaderboardFilters } from '../../state/trader.state';

@Injectable({ providedIn: 'root' })
export class TraderRepository {
  private readonly http = inject(HttpClient);
  private readonly url  = `${environment.apiUrl}/traders`;

  /**
   * GET /api/v1/traders?limit=50
   * Retorna lista de traders do leaderboard
   */
  getLeaderboard(filters: LeaderboardFilters): Observable<Trader[]> {
    let params = new HttpParams().set('limit', filters.limit);

    return this.http.get<TraderDTO[]>(this.url, { params }).pipe(
      map(dtos => dtos.map(TraderMapper.toDomain))
    );
  }

  /**
   * GET /api/v1/traders/{wallet}/positions
   * Retorna todas as posições de um trader para montar o TraderDetail
   */
  getPositionsByWallet(walletAddress: string): Observable<TraderDetail> {
    return this.http
      .get<{ trader: TraderDTO; positions: TraderPositionDTO[] }>(
        `${this.url}/${walletAddress}/positions`
      )
      .pipe(
        map(response =>
          TraderMapper.toDetailDomain(response.trader, response.positions)
        )
      );
  }
}

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Trader } from '../../domain/models/trader.model';
import { TraderPosition } from '../../domain/models/trader-position.model';
import { TraderDTO, TraderPositionDTO } from '../dto/api.dto';
import { TraderMapper } from '../mappers/trader.mapper';

export interface FavoriteWithPositions {
  trader: Trader;
  openPositions: TraderPosition[];
}

@Injectable({ providedIn: 'root' })
export class FavoriteRepository {
  private readonly http = inject(HttpClient);
  private readonly url  = `${environment.apiUrl}/favorites`;

  /**
   * GET /api/v1/favorites
   * Retorna lista de traders favoritados com suas posições abertas
   */
  getFavorites(): Observable<FavoriteWithPositions[]> {
    return this.http.get<Array<{ trader: TraderDTO; positions: TraderPositionDTO[] }>>(this.url).pipe(
      map(list =>
        list.map(item => ({
          trader:        TraderMapper.toDomain(item.trader),
          openPositions: item.positions
            .filter(p => p.open)
            .map(TraderMapper.positionToDomain),
        }))
      )
    );
  }

  /**
   * Retorna apenas os walletAddresses favoritados (para marcar no leaderboard)
   */
  getFavoriteAddresses(): Observable<Set<string>> {
    return this.getFavorites().pipe(
      map(list => new Set(list.map(f => f.trader.walletAddress)))
    );
  }

  /**
   * POST /api/v1/favorites/{wallet}
   */
  add(walletAddress: string): Observable<void> {
    return this.http.post<void>(`${this.url}/${walletAddress}`, null);
  }

  /**
   * DELETE /api/v1/favorites/{wallet}
   */
  remove(walletAddress: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${walletAddress}`);
  }
}

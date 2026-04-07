import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { User } from '../../domain/models/user.model';

@Injectable({ providedIn: 'root' })
export class UserRepository {
  private readonly http = inject(HttpClient);
  private readonly url  = `${environment.apiUrl}/users`;

  /**
   * GET /api/v1/users/me
   */
  getMe(): Observable<User> {
    return this.http.get<User>(`${this.url}/me`);
  }
}

import { Injectable } from '@angular/core';

interface JwtPayload {
  sub: string;
  email?: string;
  role?: string;
  exp: number;
  iat: number;
}

@Injectable({ providedIn: 'root' })
export class TokenService {
  private static readonly ACCESS_KEY  = 'pr_access_token';
  private static readonly REFRESH_KEY = 'pr_refresh_token';

  setTokens(accessToken: string, refreshToken: string): void {
    localStorage.setItem(TokenService.ACCESS_KEY,  accessToken);
    localStorage.setItem(TokenService.REFRESH_KEY, refreshToken);
  }

  getAccessToken(): string | null {
    return localStorage.getItem(TokenService.ACCESS_KEY);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(TokenService.REFRESH_KEY);
  }

  clearTokens(): void {
    localStorage.removeItem(TokenService.ACCESS_KEY);
    localStorage.removeItem(TokenService.REFRESH_KEY);
  }

  isTokenValid(): boolean {
    const token = this.getAccessToken();
    if (!token) return false;

    try {
      const payload = this.parseJwtPayload(token);
      const now = Math.floor(Date.now() / 1000);
      return payload.exp > now + 30; // 30s de margem
    } catch {
      return false;
    }
  }

  getTokenExpiresAt(): number | null {
    const token = this.getAccessToken();
    if (!token) return null;

    try {
      return this.parseJwtPayload(token).exp * 1000;
    } catch {
      return null;
    }
  }

  parseJwtPayload(token: string): JwtPayload {
    const parts = token.split('.');
    if (parts.length !== 3) {
      throw new Error('Token JWT inválido');
    }

    const base64 = parts[1]
      .replace(/-/g, '+')
      .replace(/_/g, '/');

    const padded = base64.padEnd(
      base64.length + ((4 - (base64.length % 4)) % 4),
      '='
    );

    const decoded = atob(padded);
    return JSON.parse(decoded) as JwtPayload;
  }
}

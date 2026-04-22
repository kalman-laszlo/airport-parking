import { Injectable, signal } from '@angular/core';

const REFRESH_KEY = 'refreshToken';

@Injectable({ providedIn: 'root' })
export class TokenService {
  private _accessToken = signal<string | null>(null);

  get accessToken(): string | null {
    return this._accessToken();
  }

  setAccessToken(token: string): void {
    this._accessToken.set(token);
  }

  clearAccessToken(): void {
    this._accessToken.set(null);
  }

  get refreshToken(): string | null {
    return localStorage.getItem(REFRESH_KEY);
  }

  setRefreshToken(token: string): void {
    localStorage.setItem(REFRESH_KEY, token);
  }

  clearRefreshToken(): void {
    localStorage.removeItem(REFRESH_KEY);
  }

  clearAll(): void {
    this.clearAccessToken();
    this.clearRefreshToken();
  }

  isAuthenticated(): boolean {
    return this._accessToken() !== null;
  }
}

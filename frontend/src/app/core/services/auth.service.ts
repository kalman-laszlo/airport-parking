import { Injectable, inject, signal, computed } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, of } from 'rxjs';
import { tap, switchMap, catchError, map } from 'rxjs/operators';
import { TokenService } from './token.service';
import { AuthService as ApiAuthService } from '../../api/api/auth.service';
import { AuthResponse } from '../../api/model/authResponse.model';

export interface CurrentUser {
  email: string;
  displayName: string;
  roles: string[];
  language: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private apiAuth = inject(ApiAuthService);
  private router = inject(Router);
  private tokenService = inject(TokenService);

  private _currentUser = signal<CurrentUser | null>(null);
  readonly currentUser = this._currentUser.asReadonly();
  readonly isLoggedIn = computed(() => this._currentUser() !== null);
  readonly isAdmin = computed(() =>
    this._currentUser()?.roles.includes('ROLE_ADMIN') ?? false
  );

  login(credentials: { email: string; password: string }): Observable<CurrentUser> {
    return this.apiAuth.login(credentials).pipe(
      tap(res => {
        this.tokenService.setAccessToken(res.accessToken!);
        this.tokenService.setRefreshToken(res.refreshToken!);
      }),
      switchMap(() => this.loadProfile())
    );
  }

  logout(): void {
    this.apiAuth.logout().subscribe({ error: () => {} });
    this.tokenService.clearAll();
    this._currentUser.set(null);
    this.router.navigate(['/login']);
  }

  loadProfile(): Observable<CurrentUser> {
    return this.apiAuth.me().pipe(
      map(userInfo => {
        const user: CurrentUser = {
          email: userInfo.email ?? '',
          displayName: userInfo.displayName ?? '',
          roles: userInfo.roles ?? [],
          language: userInfo.language ?? 'hu'
        };
        this._currentUser.set(user);
        return user;
      })
    );
  }

  refreshTokens(): Observable<AuthResponse> {
    const refreshToken = this.tokenService.refreshToken;
    return this.apiAuth.refreshToken({ refreshToken: refreshToken! }).pipe(
      tap(res => {
        this.tokenService.setAccessToken(res.accessToken!);
        this.tokenService.setRefreshToken(res.refreshToken!);
      })
    );
  }

  clearSession(): void {
    this.tokenService.clearAll();
    this._currentUser.set(null);
  }

  /** Called at app startup to silently restore session from localStorage refresh token. */
  initSession(): Observable<CurrentUser | null> {
    const refreshToken = this.tokenService.refreshToken;
    if (!refreshToken) return of(null);

    return this.refreshTokens().pipe(
      switchMap(() => this.loadProfile()),
      catchError(() => {
        this.tokenService.clearAll();
        return of(null);
      })
    );
  }
}

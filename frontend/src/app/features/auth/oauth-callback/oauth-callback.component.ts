import { Component, OnInit, inject, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { TokenService } from '../../../core/services/token.service';
import { AuthService } from '../../../core/services/auth.service';

/**
 * Landing page after Google OAuth2 login.
 * The backend redirects here with ?accessToken=...&refreshToken=...
 * We store the tokens then load the user profile before navigating to /profile.
 */
@Component({
  selector: 'app-oauth-callback',
  imports: [],
  template: `<p style="text-align:center;margin-top:3rem;color:#757575">Signing you in…</p>`
})
export class OAuthCallbackComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private tokenService = inject(TokenService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const accessToken = params.get('accessToken');
    const refreshToken = params.get('refreshToken');

    if (accessToken && refreshToken) {
      this.tokenService.setAccessToken(accessToken);
      this.tokenService.setRefreshToken(refreshToken);
      this.authService.loadProfile().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => this.router.navigate(['/reservations']),
        error: () => this.router.navigate(['/login'])
      });
    } else {
      this.router.navigate(['/login']);
    }
  }
}

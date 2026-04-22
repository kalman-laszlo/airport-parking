import { ApplicationConfig, APP_INITIALIZER, LOCALE_ID, inject, Injectable } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { DateAdapter, MAT_DATE_FORMATS, MAT_DATE_LOCALE, MAT_NATIVE_DATE_FORMATS } from '@angular/material/core';
import { Platform } from '@angular/cdk/platform';
import { switchMap } from 'rxjs';
import { Observable } from 'rxjs';
import { provideTransloco, TranslocoLoader, Translation, TranslocoService } from '@jsverse/transloco';
import { routes } from './app.routes';
import { BASE_PATH } from './api/variables';
import { authInterceptor } from './core/interceptors/auth.interceptor';
import { refreshInterceptor } from './core/interceptors/refresh.interceptor';
import { AuthService } from './core/services/auth.service';
import { HungarianDateAdapter } from './core/adapters/hungarian-date-adapter';

@Injectable({ providedIn: 'root' })
class AppTranslocoLoader implements TranslocoLoader {
  private http = inject(HttpClient);
  getTranslation(lang: string): Observable<Translation> {
    return this.http.get<Translation>(`/assets/i18n/${lang}.json`);
  }
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    { provide: BASE_PATH, useValue: '' },
    provideAnimationsAsync(),
    provideHttpClient(withInterceptors([authInterceptor, refreshInterceptor])),
    { provide: LOCALE_ID, useValue: 'hu' },
    { provide: MAT_DATE_LOCALE, useValue: 'hu' },
    { provide: DateAdapter, useClass: HungarianDateAdapter, deps: [MAT_DATE_LOCALE, Platform] },
    { provide: MAT_DATE_FORMATS, useValue: MAT_NATIVE_DATE_FORMATS },
    provideTransloco({
      config: {
        availableLangs: ['hu', 'en'],
        defaultLang: 'hu',
        reRenderOnLangChange: true,
        prodMode: false,
      },
      loader: AppTranslocoLoader
    }),
    {
      provide: APP_INITIALIZER,
      useFactory: () => {
        const authService = inject(AuthService);
        const translocoService = inject(TranslocoService);
        return () => authService.initSession().pipe(
          switchMap(user => {
            const lang = user?.language ?? 'hu';
            translocoService.setActiveLang(lang);
            return translocoService.load(lang);
          })
        );
      },
      multi: true
    }
  ]
};

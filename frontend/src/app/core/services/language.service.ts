import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { TranslocoService } from '@jsverse/transloco';

@Injectable({ providedIn: 'root' })
export class LanguageService {
  private translocoService = inject(TranslocoService);
  private http = inject(HttpClient);

  setLanguage(lang: 'hu' | 'en'): void {
    this.translocoService.load(lang).subscribe(() => {
      this.translocoService.setActiveLang(lang);
    });
    this.http.patch('/api/auth/me', { language: lang }).subscribe({ error: () => {} });
  }
}

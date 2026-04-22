import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { AuthService } from '../../core/services/auth.service';
import { LanguageService } from '../../core/services/language.service';

@Component({
  selector: 'app-profile',
  imports: [MatButtonModule, MatButtonToggleModule, TranslocoPipe],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss'
})
export class ProfileComponent {
  protected auth = inject(AuthService);
  private languageService = inject(LanguageService);
  private translocoService = inject(TranslocoService);

  protected currentLang = toSignal(
    this.translocoService.langChanges$,
    { initialValue: this.translocoService.getActiveLang() }
  );

  protected onLanguageChange(lang: 'hu' | 'en'): void {
    this.languageService.setLanguage(lang);
  }
}

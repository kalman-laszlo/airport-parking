import { Inject, Optional } from '@angular/core';
import { MAT_DATE_LOCALE, NativeDateAdapter } from '@angular/material/core';
import { Platform } from '@angular/cdk/platform';

export class HungarianDateAdapter extends NativeDateAdapter {
  constructor(
    @Optional() @Inject(MAT_DATE_LOCALE) matDateLocale: string,
    platform: Platform,
  ) {
    super(matDateLocale, platform);
  }

  override getFirstDayOfWeek(): number {
    return 1; // Monday
  }
}

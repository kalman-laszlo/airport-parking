import { Component, inject, signal, computed, OnInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NgTemplateOutlet, DatePipe } from '@angular/common';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ReservationsService } from '../../../api/api/reservations.service';
import { ReservationResponse } from '../../../api/model/reservationResponse.model';
import { ReservationCalendarResponse } from '../../../api/model/reservationCalendarResponse.model';
import { ReservationFormComponent } from '../reservation-form/reservation-form.component';
import { ReservationOrderDialogComponent } from '../reservation-order-dialog/reservation-order-dialog.component';

interface CalendarDay {
  date: string;
  dayNumber: number;
  isBlank: boolean;
}

@Component({
  selector: 'app-reservation-screen',
  imports: [
    NgTemplateOutlet, DatePipe, TranslocoPipe,
    MatButtonToggleModule, MatButtonModule, MatIconModule,
    MatTableModule, MatPaginatorModule, MatProgressSpinnerModule, MatTooltipModule
  ],
  templateUrl: './reservation-screen.component.html',
  styleUrl: './reservation-screen.component.scss'
})
export class ReservationScreenComponent implements OnInit {
  private reservationsService = inject(ReservationsService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);
  private t = inject(TranslocoService);
  private destroyRef = inject(DestroyRef);

  protected viewMode = signal<'calendar' | 'open' | 'noOrder' | 'unsettled'>('calendar');

  protected today = new Date();
  protected currentYear = signal(this.today.getFullYear());
  protected currentMonth = signal(this.today.getMonth() + 1);

  protected isCurrentMonth = computed(() =>
    this.currentYear() === this.today.getFullYear() &&
    this.currentMonth() === this.today.getMonth() + 1
  );

  protected calendarCounts = signal<Record<string, number>>({});
  protected monthReservationCount = signal(0);
  protected maxDayCount = computed(() => Math.max(1, ...Object.values(this.calendarCounts())));
  protected legendSteps = computed(() => Array.from({ length: this.maxDayCount() + 1 }, (_, i) => i));
  protected selectedDateFormatted = computed(() => {
    const d = this.selectedDate();
    if (!d) return '';
    const date = new Date(d + 'T12:00:00');
    const lang = this.t.getActiveLang();
    return date.toLocaleDateString(lang === 'hu' ? 'hu-HU' : 'en-GB', {
      weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
    });
  });
  protected openCount = signal(0);
  protected noOrderCount = signal(0);
  protected unsettledCount = signal(0);
  protected selectedDate = signal<string | null>(null);

  protected reservations = signal<ReservationResponse[]>([]);
  protected loading = signal(false);
  protected totalElements = signal(0);
  protected pageIndex = signal(0);
  protected pageSize = signal(20);

  protected columns = ['reservationNumber', 'customerName', 'vehicleRegistrationPlate', 'bookedFrom', 'carPark', 'bookedTo', 'actions'];

  private colorFromRatio(ratio: number): string {
    const r = Math.round(255 * (1 - ratio * 0.75));
    const g = Math.round(255 * (1 - ratio * 0.65));
    return `rgb(${r},${g},255)`;
  }

  protected heatColor(date: string): string | null {
    const count = this.calendarCounts()[date];
    if (!count) return null;
    return this.colorFromRatio(count / this.maxDayCount());
  }

  protected legendColor(step: number): string {
    return this.colorFromRatio(step / this.maxDayCount());
  }

  protected calendarDays = computed<CalendarDay[]>(() => {
    const year = this.currentYear();
    const month = this.currentMonth();
    const firstDay = new Date(year, month - 1, 1);
    const daysInMonth = new Date(year, month, 0).getDate();
    // Monday=0 offset (0=Mon,...,6=Sun)
    let startOffset = firstDay.getDay() - 1;
    if (startOffset < 0) startOffset = 6;

    const days: CalendarDay[] = [];
    for (let i = 0; i < startOffset; i++) {
      days.push({ date: '', dayNumber: 0, isBlank: true });
    }
    for (let d = 1; d <= daysInMonth; d++) {
      const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
      days.push({ date: dateStr, dayNumber: d, isBlank: false });
    }
    return days;
  });

  protected monthLabel = computed(() => {
    const d = new Date(this.currentYear(), this.currentMonth() - 1, 1);
    return d.toLocaleDateString('hu', { year: 'numeric', month: 'long' });
  });

  ngOnInit(): void {
    this.loadCalendar();
    this.loadOpenCount();
    this.loadNoOrderCount();
    this.loadUnsettledCount();
  }

  private loadOpenCount(): void {
    this.reservationsService.listReservations(0, 1, undefined, true)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({ next: page => this.openCount.set(page.totalElements ?? 0) });
  }

  private loadNoOrderCount(): void {
    this.reservationsService.listReservations(0, 1, undefined, undefined, undefined, true)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({ next: page => this.noOrderCount.set(page.totalElements ?? 0) });
  }

  private loadUnsettledCount(): void {
    this.reservationsService.listReservations(0, 1, undefined, undefined, true)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({ next: page => this.unsettledCount.set(page.totalElements ?? 0) });
  }

  protected loadCalendar(): void {
    this.reservationsService.getReservationCalendar(this.currentYear(), this.currentMonth()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (response: ReservationCalendarResponse) => {
        this.calendarCounts.set(response.dailyCounts ?? {});
        this.monthReservationCount.set(response.totalReservations ?? 0);
      },
      error: () => {}
    });
  }

  protected goToCurrentMonth(): void {
    this.currentYear.set(this.today.getFullYear());
    this.currentMonth.set(this.today.getMonth() + 1);
    this.selectedDate.set(null);
    this.reservations.set([]);
    this.loadCalendar();
  }

  protected prevMonth(): void {
    if (this.currentMonth() === 1) {
      this.currentYear.update(y => y - 1);
      this.currentMonth.set(12);
    } else {
      this.currentMonth.update(m => m - 1);
    }
    this.selectedDate.set(null);
    this.reservations.set([]);
    this.loadCalendar();
  }

  protected nextMonth(): void {
    if (this.currentMonth() === 12) {
      this.currentYear.update(y => y + 1);
      this.currentMonth.set(1);
    } else {
      this.currentMonth.update(m => m + 1);
    }
    this.selectedDate.set(null);
    this.reservations.set([]);
    this.loadCalendar();
  }

  protected selectDay(date: string): void {
    if (!this.calendarCounts()[date]) {
      this.selectedDate.set(null);
      this.reservations.set([]);
      return;
    }
    this.selectedDate.set(date);
    this.pageIndex.set(0);
    this.loadReservationsForDate(date);
  }

  protected loadReservationsForDate(date: string): void {
    this.loading.set(true);
    this.reservationsService.listReservations(this.pageIndex(), this.pageSize(), date).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.reservations.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => { this.loading.set(false); }
    });
  }

  protected loadOpenReservations(): void {
    this.loading.set(true);
    this.reservationsService.listReservations(this.pageIndex(), this.pageSize(), undefined, true).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.reservations.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => { this.loading.set(false); }
    });
  }

  protected loadNoOrderReservations(): void {
    this.loading.set(true);
    this.reservationsService.listReservations(this.pageIndex(), this.pageSize(), undefined, undefined, undefined, true).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.reservations.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => { this.loading.set(false); }
    });
  }

  protected loadUnsettledReservations(): void {
    this.loading.set(true);
    this.reservationsService.listReservations(this.pageIndex(), this.pageSize(), undefined, undefined, true).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.reservations.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => { this.loading.set(false); }
    });
  }

  protected onViewModeChange(mode: 'calendar' | 'open' | 'noOrder' | 'unsettled'): void {
    this.viewMode.set(mode);
    this.selectedDate.set(null);
    this.reservations.set([]);
    this.pageIndex.set(0);
    if (mode === 'open') {
      this.loadOpenReservations();
    } else if (mode === 'noOrder') {
      this.loadNoOrderReservations();
    } else if (mode === 'unsettled') {
      this.loadUnsettledReservations();
    } else {
      this.loadCalendar();
    }
  }

  protected onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    if (this.viewMode() === 'open') {
      this.loadOpenReservations();
    } else if (this.viewMode() === 'noOrder') {
      this.loadNoOrderReservations();
    } else if (this.viewMode() === 'unsettled') {
      this.loadUnsettledReservations();
    } else if (this.selectedDate()) {
      this.loadReservationsForDate(this.selectedDate()!);
    }
  }

  protected openCreateDialog(): void {
    const ref = this.dialog.open(ReservationFormComponent, { width: '85vw', maxWidth: '1300px', data: {} });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.reservationsService.createReservation(result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('reservations.created'), '', { duration: 2000 });
            this.loadCalendar();
            this.loadOpenCount();
            this.loadNoOrderCount();
            this.loadUnsettledCount();
            if (this.selectedDate()) this.loadReservationsForDate(this.selectedDate()!);
            else if (this.viewMode() === 'open') this.loadOpenReservations();
            else if (this.viewMode() === 'noOrder') this.loadNoOrderReservations();
            else if (this.viewMode() === 'unsettled') this.loadUnsettledReservations();
          },
          error: () => this.snackBar.open(this.t.translate('reservations.failedCreate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected openEditDialog(reservation: ReservationResponse): void {
    const ref = this.dialog.open(ReservationFormComponent, { width: '85vw', maxWidth: '1300px', data: { reservation } });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.reservationsService.updateReservation(reservation.id!, result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('reservations.updated'), '', { duration: 2000 });
            this.loadCalendar();
            this.loadOpenCount();
            this.loadNoOrderCount();
            this.loadUnsettledCount();
            if (this.selectedDate()) this.loadReservationsForDate(this.selectedDate()!);
            else if (this.viewMode() === 'open') this.loadOpenReservations();
            else if (this.viewMode() === 'noOrder') this.loadNoOrderReservations();
            else if (this.viewMode() === 'unsettled') this.loadUnsettledReservations();
          },
          error: () => this.snackBar.open(this.t.translate('reservations.failedUpdate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected openOrderDialog(reservation: ReservationResponse): void {
    const ref = this.dialog.open(ReservationOrderDialogComponent, {
      width: '85vw',
      maxWidth: '1300px',
      data: { reservation }
    });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(saved => {
      if (saved) {
        this.loadNoOrderCount();
        this.loadUnsettledCount();
        if (this.viewMode() === 'noOrder') this.loadNoOrderReservations();
        else if (this.viewMode() === 'unsettled') this.loadUnsettledReservations();
      }
    });
  }

  protected deleteReservation(reservation: ReservationResponse): void {
    if (!confirm(this.t.translate('reservations.deleteConfirm', { number: reservation.reservationNumber }))) return;
    this.reservationsService.deleteReservation(reservation.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.snackBar.open(this.t.translate('reservations.deleted'), '', { duration: 2000 });
        this.loadCalendar();
        this.loadOpenCount();
        this.loadNoOrderCount();
        this.loadUnsettledCount();
        if (this.selectedDate()) this.loadReservationsForDate(this.selectedDate()!);
        else if (this.viewMode() === 'open') this.loadOpenReservations();
        else if (this.viewMode() === 'noOrder') this.loadNoOrderReservations();
        else if (this.viewMode() === 'unsettled') this.loadUnsettledReservations();
      },
      error: () => this.snackBar.open(this.t.translate('reservations.failedDelete'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }
}

import {
  Component, inject, signal, computed, OnInit, OnDestroy, AfterViewInit,
  ViewChild, ElementRef, effect, DestroyRef
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialogModule, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import {
  Chart, LineController, LineElement, PointElement,
  BarController, BarElement,
  LinearScale, CategoryScale, Tooltip, Legend, Filler
} from 'chart.js';
import { CarParksService } from '../../../api/api/carParks.service';
import { CarParkResponse } from '../../../api/model/carParkResponse.model';

Chart.register(LineController, LineElement, PointElement, BarController, BarElement,
               LinearScale, CategoryScale, Tooltip, Legend, Filler);

export interface CarParkUsageDialogData {
  carPark: CarParkResponse;
}

interface CalendarDay {
  date: string;
  dayNumber: number;
  isBlank: boolean;
}

@Component({
  selector: 'app-car-park-usage-dialog',
  imports: [
    MatDialogModule, MatButtonToggleModule, MatButtonModule,
    MatIconModule, MatProgressSpinnerModule, TranslocoPipe
  ],
  templateUrl: './car-park-usage-dialog.component.html',
  styleUrl: './car-park-usage-dialog.component.scss'
})
export class CarParkUsageDialogComponent implements OnInit, AfterViewInit, OnDestroy {
  private carParksService = inject(CarParksService);
  private t = inject(TranslocoService);
  protected data: CarParkUsageDialogData = inject(MAT_DIALOG_DATA);
  private destroyRef = inject(DestroyRef);

  protected carPark = this.data.carPark;
  protected viewMode = signal<'chart' | 'bar' | 'heatmap'>('chart');
  protected loading = signal(false);

  private today = new Date();
  protected currentYear = signal(this.today.getFullYear());
  protected currentMonth = signal(this.today.getMonth() + 1);
  protected usageData = signal<Record<string, number>>({});

  protected calendarDays = computed<CalendarDay[]>(() => {
    const year = this.currentYear();
    const month = this.currentMonth();
    const firstDay = new Date(year, month - 1, 1);
    const daysInMonth = new Date(year, month, 0).getDate();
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

  protected isCurrentMonth = computed(() =>
    this.currentYear() === this.today.getFullYear() &&
    this.currentMonth() === this.today.getMonth() + 1
  );

  protected maxCars = computed(() => Math.max(1, ...Object.values(this.usageData())));

  @ViewChild('chartCanvas') chartCanvas!: ElementRef<HTMLCanvasElement>;
  private chart: Chart | null = null;
  private viewInitialized = false;

  constructor() {
    effect(() => {
      this.usageData(); // track for reactivity
      const mode = this.viewMode();
      const isLoading = this.loading();
      if (this.viewInitialized && (mode === 'chart' || mode === 'bar') && !isLoading) {
        setTimeout(() => this.rebuildChart(), 0);
      }
    });
  }

  ngOnInit(): void {
    this.loadUsage();
  }

  ngAfterViewInit(): void {
    this.viewInitialized = true;
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }

  protected loadUsage(): void {
    this.loading.set(true);
    this.carParksService.getCarParkUsage(this.carPark.id!, this.currentYear(), this.currentMonth())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: data => {
          this.usageData.set(data as Record<string, number>);
          this.loading.set(false);
        },
        error: () => this.loading.set(false)
      });
  }

  protected prevMonth(): void {
    if (this.currentMonth() === 1) {
      this.currentYear.update(y => y - 1);
      this.currentMonth.set(12);
    } else {
      this.currentMonth.update(m => m - 1);
    }
    this.loadUsage();
  }

  protected nextMonth(): void {
    if (this.currentMonth() === 12) {
      this.currentYear.update(y => y + 1);
      this.currentMonth.set(1);
    } else {
      this.currentMonth.update(m => m + 1);
    }
    this.loadUsage();
  }

  protected goToCurrentMonth(): void {
    this.currentYear.set(this.today.getFullYear());
    this.currentMonth.set(this.today.getMonth() + 1);
    this.loadUsage();
  }

  protected onViewModeChange(mode: 'chart' | 'bar' | 'heatmap'): void {
    this.viewMode.set(mode);
  }

  protected heatColor(count: number): string {
    const ratio = count / this.maxCars();
    const r = Math.round(255 * (1 - ratio * 0.75));
    const g = Math.round(255 * (1 - ratio * 0.65));
    const b = 255;
    return `rgb(${r},${g},${b})`;
  }

  private rebuildChart(): void {
    if (!this.chartCanvas) return;
    this.chart?.destroy();

    const data = this.usageData();
    const daysInMonth = new Date(this.currentYear(), this.currentMonth(), 0).getDate();
    const labels: string[] = [];
    const values: number[] = [];
    for (let d = 1; d <= daysInMonth; d++) {
      const dateStr = `${this.currentYear()}-${String(this.currentMonth()).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
      labels.push(String(d));
      values.push(data[dateStr] ?? 0);
    }

    const isBar = this.viewMode() === 'bar';
    this.chart = new Chart(this.chartCanvas.nativeElement, {
      type: isBar ? 'bar' : 'line',
      data: {
        labels,
        datasets: [{
          label: this.t.translate('carParks.carsCount'),
          data: values,
          ...(isBar ? {
            backgroundColor: 'rgba(63, 81, 181, 0.7)',
            borderColor: 'rgba(63, 81, 181, 1)',
            borderWidth: 1,
            borderRadius: 3,
          } : {
            fill: true,
            tension: 0,
            borderColor: 'rgba(63, 81, 181, 1)',
            backgroundColor: 'rgba(63, 81, 181, 0.1)',
            pointBackgroundColor: 'rgba(63, 81, 181, 1)',
          })
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: true,
        scales: {
          y: { beginAtZero: true, ticks: { stepSize: 1 } }
        },
        plugins: {
          legend: { display: false },
          tooltip: { mode: 'index' }
        }
      }
    });
  }
}

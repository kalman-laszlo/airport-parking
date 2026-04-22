import { Component, inject, signal, OnInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { CarParksService } from '../../../api/api/carParks.service';
import { CarParkResponse } from '../../../api/model/carParkResponse.model';
import { CarParkFormComponent } from '../car-park-form/car-park-form.component';
import { CarParkUsageDialogComponent } from '../car-park-usage-dialog/car-park-usage-dialog.component';

@Component({
  selector: 'app-car-park-list',
  imports: [MatTableModule, MatButtonModule, MatIconModule, MatPaginatorModule, MatProgressSpinnerModule, MatTooltipModule, TranslocoPipe],
  templateUrl: './car-park-list.component.html',
  styleUrl: './car-park-list.component.scss'
})
export class CarParkListComponent implements OnInit {
  private carParksService = inject(CarParksService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);
  private t = inject(TranslocoService);
  private destroyRef = inject(DestroyRef);

  protected carParks = signal<CarParkResponse[]>([]);
  protected loading = signal(false);
  protected totalElements = signal(0);
  protected pageIndex = signal(0);
  protected pageSize = signal(20);

  protected columns = ['name', 'location', 'phone', 'email', 'actions'];

  ngOnInit(): void {
    this.loadCarParks();
  }

  protected loadCarParks(): void {
    this.loading.set(true);
    this.carParksService.listCarParks(this.pageIndex(), this.pageSize()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.carParks.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.snackBar.open(this.t.translate('carParks.failedLoad'), this.t.translate('common.dismiss'), { duration: 3000 });
      }
    });
  }

  protected onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadCarParks();
  }

  protected openCreateDialog(): void {
    const ref = this.dialog.open(CarParkFormComponent, { width: '400px', data: {} });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.carParksService.createCarPark(result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('carParks.created'), '', { duration: 2000 });
            this.loadCarParks();
          },
          error: () => this.snackBar.open(this.t.translate('carParks.failedCreate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected openEditDialog(carPark: CarParkResponse): void {
    const ref = this.dialog.open(CarParkFormComponent, { width: '400px', data: { carPark } });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.carParksService.updateCarPark(carPark.id!, result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('carParks.updated'), '', { duration: 2000 });
            this.loadCarParks();
          },
          error: () => this.snackBar.open(this.t.translate('carParks.failedUpdate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected openUsageDialog(carPark: CarParkResponse): void {
    this.dialog.open(CarParkUsageDialogComponent, { width: '85vw', maxWidth: '1300px', data: { carPark } });
  }

  protected deleteCarPark(carPark: CarParkResponse): void {
    if (!confirm(this.t.translate('carParks.deleteConfirm', { name: carPark.name }))) return;
    this.carParksService.deleteCarPark(carPark.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.snackBar.open(this.t.translate('carParks.deleted'), '', { duration: 2000 });
        this.loadCarParks();
      },
      error: () => this.snackBar.open(this.t.translate('carParks.failedDelete'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }
}

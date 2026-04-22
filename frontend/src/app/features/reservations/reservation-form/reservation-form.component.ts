import { Component, inject, OnInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { TranslocoPipe } from '@jsverse/transloco';
import { CustomersService } from '../../../api/api/customers.service';
import { CarParksService } from '../../../api/api/carParks.service';
import { CustomerResponse } from '../../../api/model/customerResponse.model';
import { CarParkResponse } from '../../../api/model/carParkResponse.model';
import { ReservationResponse } from '../../../api/model/reservationResponse.model';

export interface ReservationFormData {
  reservation?: ReservationResponse;
}

/** Convert the date picked in the datepicker to YYYY-MM-DDT00:00:00Z.
 *  Using local date components avoids toISOString() converting midnight
 *  local time to the previous day in UTC. */
function toUtcDateISO(d: Date): string {
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}T00:00:00Z`;
}

@Component({
  selector: 'app-reservation-form',
  imports: [
    ReactiveFormsModule, TranslocoPipe,
    MatDialogModule, MatFormFieldModule, MatInputModule,
    MatSelectModule, MatButtonModule, MatDatepickerModule
  ],
  templateUrl: './reservation-form.component.html'
})
export class ReservationFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<ReservationFormComponent>);
  protected data: ReservationFormData = inject(MAT_DIALOG_DATA);
  private customersService = inject(CustomersService);
  private carParksService = inject(CarParksService);
  private destroyRef = inject(DestroyRef);

  protected isEdit = !!this.data?.reservation;
  protected customers: CustomerResponse[] = [];
  protected carParks: CarParkResponse[] = [];

  private r = this.data?.reservation;

  protected form = this.fb.group({
    customerId:                [this.r?.customerId ?? '',                Validators.required],
    carParkId:                 [this.r?.carParkId ?? '',                 Validators.required],
    reservationNumber:         [this.r?.reservationNumber ?? '',         Validators.required],
    bookedFrom:                [this.r?.bookedFrom ? new Date(this.r.bookedFrom) : null, Validators.required],
    bookedTo:                  [this.r?.bookedTo   ? new Date(this.r.bookedTo)   : null],
    vehicleRegistrationPlate:  [this.r?.vehicleRegistrationPlate ?? '',  Validators.required],
    vehicleManufacturer:       [this.r?.vehicleManufacturer ?? ''],
    vehicleModel:              [this.r?.vehicleModel ?? ''],
    flightIataIcao:            [this.r?.flightIataIcao ?? ''],
    flightDetails:             [this.r?.flightDetails ?? ''],
    noOfPersons:               [this.r?.noOfPersons ?? null as number | null],
    keyHangerNumber:           [this.r?.keyHangerNumber ?? ''],
    remark:                    [this.r?.remark ?? '']
  });

  ngOnInit(): void {
    this.customersService.listCustomers(0, 200).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(page => {
      this.customers = page.content ?? [];
    });
    this.carParksService.listCarParks(0, 200).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(page => {
      this.carParks = page.content ?? [];
      if (!this.isEdit && this.carParks.length > 0) {
        this.form.patchValue({ carParkId: this.carParks[0].id });
      }
    });
  }

  protected submit(): void {
    if (this.form.invalid) return;
    const v = this.form.value;
    this.dialogRef.close({
      ...v,
      bookedFrom: v.bookedFrom ? toUtcDateISO(v.bookedFrom as Date) : null,
      bookedTo:   v.bookedTo   ? toUtcDateISO(v.bookedTo   as Date) : null
    });
  }

  protected cancel(): void {
    this.dialogRef.close();
  }
}

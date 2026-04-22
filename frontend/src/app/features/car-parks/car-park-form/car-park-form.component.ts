import { Component, inject } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { TranslocoPipe } from '@jsverse/transloco';
import { CarParkResponse } from '../../../api/model/carParkResponse.model';

export interface CarParkFormData {
  carPark?: CarParkResponse;
}

@Component({
  selector: 'app-car-park-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, TranslocoPipe],
  templateUrl: './car-park-form.component.html'
})
export class CarParkFormComponent {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<CarParkFormComponent>);
  protected data: CarParkFormData = inject(MAT_DIALOG_DATA);

  protected isEdit = !!this.data?.carPark;

  protected form = this.fb.group({
    name: [this.data?.carPark?.name ?? '', Validators.required],
    location: [this.data?.carPark?.location ?? ''],
    phone: [this.data?.carPark?.phone ?? ''],
    email: [this.data?.carPark?.email ?? '']
  });

  protected submit(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  protected cancel(): void {
    this.dialogRef.close();
  }
}

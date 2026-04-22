import { Component, inject } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { TranslocoPipe } from '@jsverse/transloco';
import { CustomerResponse } from '../../../api/model/customerResponse.model';

export interface CustomerFormData {
  customer?: CustomerResponse;
}

@Component({
  selector: 'app-customer-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, TranslocoPipe],
  templateUrl: './customer-form.component.html'
})
export class CustomerFormComponent {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<CustomerFormComponent>);
  protected data: CustomerFormData = inject(MAT_DIALOG_DATA);

  protected isEdit = !!this.data?.customer;

  protected form = this.fb.group({
    name: [this.data?.customer?.name ?? '', Validators.required],
    email: [this.data?.customer?.email ?? '', [Validators.required, Validators.email]],
    phone: [this.data?.customer?.phone ?? ''],
    language: [this.data?.customer?.language ?? 'hu']
  });

  protected submit(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  protected cancel(): void {
    this.dialogRef.close();
  }
}

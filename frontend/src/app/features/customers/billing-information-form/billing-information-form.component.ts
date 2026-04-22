import { Component, inject } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { TranslocoPipe } from '@jsverse/transloco';
import { BillingInformationResponse } from '../../../api/model/billingInformationResponse.model';

export interface BillingInformationFormData {
  customerId: string;
  billingInfo?: BillingInformationResponse;
}

@Component({
  selector: 'app-billing-information-form',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, TranslocoPipe],
  templateUrl: './billing-information-form.component.html'
})
export class BillingInformationFormComponent {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<BillingInformationFormComponent>);
  protected data: BillingInformationFormData = inject(MAT_DIALOG_DATA);

  protected isEdit = !!this.data?.billingInfo;

  protected form = this.fb.group({
    billingInfoName: [this.data?.billingInfo?.billingInfoName ?? '', Validators.required],
    name: [this.data?.billingInfo?.name ?? ''],
    taxNumber: [this.data?.billingInfo?.taxNumber ?? ''],
    street: [this.data?.billingInfo?.street ?? ''],
    houseNo: [this.data?.billingInfo?.houseNo ?? ''],
    city: [this.data?.billingInfo?.city ?? ''],
    county: [this.data?.billingInfo?.county ?? ''],
    postalCode: [this.data?.billingInfo?.postalCode ?? ''],
    country: [this.data?.billingInfo?.country ?? '']
  });

  protected submit(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.value);
  }

  protected cancel(): void {
    this.dialogRef.close();
  }
}

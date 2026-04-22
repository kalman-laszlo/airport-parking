import { Component, inject, OnInit } from '@angular/core';
import { FormArray, FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDividerModule } from '@angular/material/divider';
import { TranslocoPipe } from '@jsverse/transloco';
import { CreateProductRequest } from '../../../api/model/createProductRequest.model';
import { ProductResponse } from '../../../api/model/productResponse.model';

export interface ProductFormData {
  product?: ProductResponse;
}

@Component({
  selector: 'app-product-form',
  imports: [
    ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatIconModule, MatDatepickerModule, MatNativeDateModule, MatDividerModule,
    TranslocoPipe
  ],
  templateUrl: './product-form.component.html',
  styleUrl: './product-form.component.scss'
})
export class ProductFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<ProductFormComponent>);
  protected data: ProductFormData = inject(MAT_DIALOG_DATA);

  protected isEdit = !!this.data?.product;
  protected unitOptions = Object.values(CreateProductRequest.UnitEnum);

  protected form = this.fb.group({
    name: [this.data?.product?.name ?? '', [Validators.required, Validators.maxLength(50)]],
    description: [this.data?.product?.description ?? ''],
    unit: [this.data?.product?.unit as string ?? null as string | null],
    availableFrom: [
      this.data?.product?.availableFrom ? new Date(this.data.product.availableFrom) : null as Date | null,
      Validators.required
    ],
    availableTo: [
      this.data?.product?.availableTo ? new Date(this.data.product.availableTo) : null as Date | null
    ],
    unitPrices: this.fb.array([])
  });

  get tiers(): FormArray {
    return this.form.get('unitPrices') as FormArray;
  }

  ngOnInit(): void {
    if (this.isEdit && this.data.product?.unitPrices?.length) {
      const sorted = [...this.data.product.unitPrices].sort((a, b) => (a.amount ?? 0) - (b.amount ?? 0));
      sorted.forEach(t => this.addTier(t.amount ?? null, t.price ?? null));
    } else {
      this.addTier(1, null);
    }
  }

  protected addTier(amount: number | null = null, price: number | null = null): void {
    this.tiers.push(this.fb.group({
      amount: [amount, [Validators.required, Validators.min(0.01)]],
      price: [price, [Validators.required, Validators.min(0)]]
    }));
  }

  protected removeTier(index: number): void {
    this.tiers.removeAt(index);
  }

  protected submit(): void {
    if (this.form.invalid) return;
    const value = this.form.value;
    this.dialogRef.close({
      name: value.name,
      description: value.description || null,
      unit: (value.unit as CreateProductRequest.UnitEnum) || undefined,
      availableFrom: value.availableFrom ? (value.availableFrom as Date).toISOString() : null,
      availableTo: value.availableTo ? (value.availableTo as Date).toISOString() : null,
      unitPrices: value.unitPrices
    });
  }

  protected cancel(): void {
    this.dialogRef.close();
  }
}

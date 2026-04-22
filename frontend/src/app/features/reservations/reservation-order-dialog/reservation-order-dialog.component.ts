import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormArray, FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatDividerModule } from '@angular/material/divider';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSnackBar } from '@angular/material/snack-bar';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Observable, tap } from 'rxjs';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { BillingInformationService } from '../../../api/api/billingInformation.service';
import { OrdersService } from '../../../api/api/orders.service';
import { ProductsService } from '../../../api/api/products.service';
import { AddPaymentRequest } from '../../../api/model/addPaymentRequest.model';
import { BillingInformationResponse } from '../../../api/model/billingInformationResponse.model';
import { PaymentHistoryDto } from '../../../api/model/paymentHistoryDto.model';
import { UpsertOrderRequest } from '../../../api/model/upsertOrderRequest.model';
import { ReservationResponse } from '../../../api/model/reservationResponse.model';
import { ProductPage } from '../../../api/model/productPage.model';

interface UnitPriceOption {
  id: string;
  label: string;
  price: number;
  amount: number;
  productUnit: string;
  isActive: boolean;
}

export interface ReservationOrderDialogData {
  reservation: ReservationResponse;
}

@Component({
  selector: 'app-reservation-order-dialog',
  imports: [
    ReactiveFormsModule, DatePipe, DecimalPipe, TranslocoPipe,
    MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatCheckboxModule,
    MatButtonModule, MatIconModule, MatTableModule, MatDividerModule,
    MatDatepickerModule, MatNativeDateModule, MatProgressSpinnerModule, MatTooltipModule
  ],
  templateUrl: './reservation-order-dialog.component.html',
  styleUrl: './reservation-order-dialog.component.scss'
})
export class ReservationOrderDialogComponent implements OnInit {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<ReservationOrderDialogComponent>);
  private destroyRef = inject(DestroyRef);
  protected data: ReservationOrderDialogData = inject(MAT_DIALOG_DATA);
  private ordersService = inject(OrdersService);
  private productsService = inject(ProductsService);
  private billingInformationService = inject(BillingInformationService);
  private snackBar = inject(MatSnackBar);
  private t = inject(TranslocoService);

  protected reservation = this.data.reservation;
  protected isEdit = false;
  protected loading = signal(true);
  protected saving = signal(false);
  protected sending = signal(false);
  protected createdAt: string | null = null;
  protected customerEmail: string | null = null;
  protected persistedBillingInformationId: string | null = null;

  private allUnitPrices: UnitPriceOption[] = [];
  private allUnitPricesById = new Map<string, UnitPriceOption>();
  protected activeUnitPrices: UnitPriceOption[] = [];
  private lastProductPage: ProductPage | null = null;

  protected payments: PaymentHistoryDto[] = [];
  protected billingAddresses: BillingInformationResponse[] = [];

  protected form = this.fb.group({
    invoiceNo: ['' as string | null],
    invoiceEmailSent: [false],
    billingInformationId: [null as string | null],
    details: this.fb.array([])
  });

  get details(): FormArray {
    return this.form.get('details') as FormArray;
  }

  get isSendEmailDisabled(): boolean {
    return this.sending() ||
      this.form.dirty ||
      (this.billingAddresses.length > 0 && !this.persistedBillingInformationId);
  }

  get computedTotal(): number {
    return this.details.controls.reduce((sum, ctrl) => {
      const id = ctrl.get('unitPriceId')?.value;
      const up = this.allUnitPricesById.get(id);
      return sum + (up?.price ?? 0);
    }, 0);
  }

  protected paymentForm = this.fb.group({
    paymentDate: [null as Date | null, Validators.required],
    amount: [null as number | null, [Validators.required, Validators.min(0)]],
    stage: [null as string | null, Validators.required],
    method: [null as string | null, Validators.required],
    comment: ['' as string | null]
  });

  protected stages = Object.values(AddPaymentRequest.StageEnum);
  protected methods = Object.values(AddPaymentRequest.MethodEnum);
  protected paymentColumns = ['paymentDate', 'amount', 'method', 'stage', 'comment', 'actions'];

  ngOnInit(): void {
    if (this.reservation.customerId) {
      this.billingInformationService.listBillingInformation(this.reservation.customerId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe({ next: list => this.billingAddresses = list });
    }

    this.productsService.listProducts(0, 200).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.lastProductPage = page;
        this.buildUnitPrices(page);

        this.t.langChanges$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
          if (this.lastProductPage) this.buildUnitPrices(this.lastProductPage);
        });

        this.ordersService.getOrder(this.reservation.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: order => {
            this.isEdit = true;
            this.createdAt = order.createdAt ?? null;
            this.customerEmail = order.customerEmail ?? null;
            this.persistedBillingInformationId = order.billingInformationId ?? null;
            this.form.patchValue({
              invoiceNo: order.invoiceNo ?? null,
              invoiceEmailSent: order.invoiceEmailSent ?? false,
              billingInformationId: order.billingInformationId ?? null
            });
            (order.details ?? []).forEach(detail => {
              this.addDetail(detail.unitPriceId ?? null);
              const lastIndex = this.details.length - 1;
              const unitPrice = this.allUnitPricesById.get(detail.unitPriceId ?? '');
              if (unitPrice && !unitPrice.isActive) {
                this.details.at(lastIndex).get('unitPriceId')?.disable();
              }
            });
            this.payments = [...(order.payments ?? [])];
            this.loading.set(false);
          },
          error: (err: { status?: number }) => {
            if (err.status === 404) {
              this.addDetail();
              this.autoAddDayProduct();
            } else {
              this.snackBar.open(this.t.translate('orders.failedLoad'), this.t.translate('common.dismiss'), { duration: 3000 });
            }
            this.loading.set(false);
          }
        });
      }
    });
  }

  private buildUnitPrices(page: ProductPage): void {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const lang = this.t.getActiveLang();
    this.allUnitPrices = (page.content ?? []).flatMap(product => {
      const isActive = !product.availableTo || new Date(product.availableTo) >= today;
      return (product.unitPrices ?? []).map(up => ({
        id: up.id!,
        label: product.unit
          ? `${product.name} — ${up.amount} ${this.t.translate('enums.productUnit.' + product.unit)} — ${up.price?.toLocaleString(lang)} HUF`
          : `${product.name} — ${up.price?.toLocaleString(lang)} HUF`,
        price: up.price ?? 0,
        amount: up.amount ?? 0,
        productUnit: product.unit ?? '',
        isActive
      }));
    });
    this.allUnitPricesById = new Map(this.allUnitPrices.map(u => [u.id, u]));
    this.activeUnitPrices = this.allUnitPrices.filter(u => u.isActive);
  }

  protected getOptionsForDetail(index: number): UnitPriceOption[] {
    const selectedId = this.details.at(index).get('unitPriceId')?.value;
    if (selectedId) {
      const sel = this.allUnitPricesById.get(selectedId);
      if (sel && !sel.isActive) return [sel];
    }
    return this.activeUnitPrices;
  }

  private autoAddDayProduct(): void {
    const from = this.data.reservation?.bookedFrom;
    const to = this.data.reservation?.bookedTo;
    if (!from || !to) return;
    const days = Math.round((new Date(to).getTime() - new Date(from).getTime()) / 86400000) + 1;
    const dayOptions = this.allUnitPrices.filter(o => o.isActive && o.productUnit === 'DAY');
    if (!dayOptions.length) return;
    const candidates = dayOptions.filter(o => o.amount <= days);
    const best = candidates.length
      ? candidates.reduce((a, b) => a.amount > b.amount ? a : b)
      : dayOptions[0];
    if (this.details.length === 1 && !this.details.at(0).value.unitPriceId) {
      this.details.at(0).patchValue({ unitPriceId: best.id });
    }
  }

  protected addDetail(unitPriceId: string | null = null): void {
    this.details.push(this.fb.group({ unitPriceId: [unitPriceId, Validators.required] }));
  }

  protected removeDetail(index: number): void {
    this.details.removeAt(index);
  }

  protected saveOrder(): void {
    if (this.form.invalid) return;
    if (this.paymentForm.dirty && this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }
    const v = this.form.value;
    const request: UpsertOrderRequest = {
      invoiceNo: v.invoiceNo || null,
      invoiceEmailSent: v.invoiceEmailSent ?? false,
      billingInformationId: v.billingInformationId || null,
      details: this.details.controls.map(ctrl => ({ unitPriceId: ctrl.get('unitPriceId')!.value }))
    };
    this.saving.set(true);
    const call = this.isEdit
      ? this.ordersService.updateOrder(this.reservation.id!, request)
      : this.ordersService.createOrder(this.reservation.id!, request);
    call.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        this.persistedBillingInformationId = this.form.value.billingInformationId ?? null;
        this.snackBar.open(this.t.translate('orders.orderSaved'), '', { duration: 2000 });
        if (this.paymentForm.dirty && this.paymentForm.valid) {
          this.submitPayment().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
            next: () => this.dialogRef.close(true),
            error: () => {
              this.snackBar.open(this.t.translate('orders.paymentFailed'), this.t.translate('common.dismiss'), { duration: 3000 });
              this.dialogRef.close(true);
            }
          });
        } else {
          this.dialogRef.close(true);
        }
      },
      error: () => {
        this.saving.set(false);
        this.snackBar.open(this.t.translate('orders.orderFailed'), this.t.translate('common.dismiss'), { duration: 3000 });
      }
    });
  }

  private submitPayment(): Observable<PaymentHistoryDto> {
    const v = this.paymentForm.value;
    const request: AddPaymentRequest = {
      paymentDate: (v.paymentDate as Date).toISOString(),
      amount: v.amount!,
      stage: v.stage as AddPaymentRequest.StageEnum,
      method: v.method as AddPaymentRequest.MethodEnum,
      comment: v.comment || null
    };
    return this.ordersService.addPayment(this.reservation.id!, request).pipe(
      tap(payment => {
        this.payments = [...this.payments, payment];
        this.paymentForm.reset();
        this.snackBar.open(this.t.translate('orders.paymentAdded'), '', { duration: 2000 });
      })
    );
  }

  protected addPayment(): void {
    if (this.paymentForm.invalid) return;
    this.submitPayment().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      error: () => this.snackBar.open(this.t.translate('orders.paymentFailed'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }

  protected deletePayment(paymentId: string): void {
    if (!confirm(this.t.translate('orders.deletePaymentConfirm'))) return;
    this.ordersService.deletePayment(this.reservation.id!, paymentId).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.payments = this.payments.filter(p => p.id !== paymentId);
        this.snackBar.open(this.t.translate('orders.paymentDeleted'), '', { duration: 2000 });
      },
      error: () => this.snackBar.open(this.t.translate('orders.paymentDeleteFailed'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }

  protected sendEmail(): void {
    this.sending.set(true);
    this.ordersService.sendReceiptEmail(this.reservation.id!)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => {
          this.sending.set(false);
          this.snackBar.open(
            this.t.translate('orders.emailSent', { email: res.sentTo }),
            '', { duration: 3000 }
          );
          this.form.patchValue({ invoiceEmailSent: true });
        },
        error: (err: { status?: number }) => {
          this.sending.set(false);
          const msg = err.status === 400
            ? this.t.translate('orders.emailNoAddress')
            : this.t.translate('orders.emailFailed');
          this.snackBar.open(msg, this.t.translate('common.dismiss'), { duration: 4000 });
        }
      });
  }

  protected cancel(): void {
    this.dialogRef.close();
  }
}

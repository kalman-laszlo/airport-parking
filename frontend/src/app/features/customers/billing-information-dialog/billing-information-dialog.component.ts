import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { BillingInformationService } from '../../../api/api/billingInformation.service';
import { BillingInformationResponse } from '../../../api/model/billingInformationResponse.model';
import { CustomerResponse } from '../../../api/model/customerResponse.model';
import { BillingInformationFormComponent } from '../billing-information-form/billing-information-form.component';

export interface BillingInformationDialogData {
  customer: CustomerResponse;
}

@Component({
  selector: 'app-billing-information-dialog',
  imports: [
    MatDialogModule, MatTableModule, MatButtonModule, MatIconModule,
    MatProgressSpinnerModule, TranslocoPipe
  ],
  templateUrl: './billing-information-dialog.component.html'
})
export class BillingInformationDialogComponent implements OnInit {
  private dialogRef = inject(MatDialogRef<BillingInformationDialogComponent>);
  private dialog = inject(MatDialog);
  private destroyRef = inject(DestroyRef);
  private billingInfoService = inject(BillingInformationService);
  private snackBar = inject(MatSnackBar);
  private t = inject(TranslocoService);

  protected data: BillingInformationDialogData = inject(MAT_DIALOG_DATA);
  protected customer = this.data.customer;

  protected billingInfoList = signal<BillingInformationResponse[]>([]);
  protected loading = signal(false);

  protected columns = ['billingInfoName', 'name', 'taxNumber', 'city', 'country', 'actions'];

  ngOnInit(): void {
    this.loadList();
  }

  protected loadList(): void {
    this.loading.set(true);
    this.billingInfoService.listBillingInformation(this.customer.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: list => {
        this.billingInfoList.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.snackBar.open(this.t.translate('billingInfo.failedLoad'), this.t.translate('common.dismiss'), { duration: 3000 });
      }
    });
  }

  protected openCreateForm(): void {
    const ref = this.dialog.open(BillingInformationFormComponent, {
      width: '85vw',
      maxWidth: '1300px',
      data: { customerId: this.customer.id }
    });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (!result) return;
      this.billingInfoService.createBillingInformation(this.customer.id!, result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          this.snackBar.open(this.t.translate('billingInfo.created'), '', { duration: 2000 });
          this.loadList();
        },
        error: () => this.snackBar.open(this.t.translate('billingInfo.failedCreate'), this.t.translate('common.dismiss'), { duration: 3000 })
      });
    });
  }

  protected openEditForm(billingInfo: BillingInformationResponse): void {
    const ref = this.dialog.open(BillingInformationFormComponent, {
      width: '85vw',
      maxWidth: '1300px',
      data: { customerId: this.customer.id, billingInfo }
    });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (!result) return;
      this.billingInfoService.updateBillingInformation(this.customer.id!, billingInfo.id!, result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          this.snackBar.open(this.t.translate('billingInfo.updated'), '', { duration: 2000 });
          this.loadList();
        },
        error: () => this.snackBar.open(this.t.translate('billingInfo.failedUpdate'), this.t.translate('common.dismiss'), { duration: 3000 })
      });
    });
  }

  protected deleteBillingInfo(billingInfo: BillingInformationResponse): void {
    if (!confirm(this.t.translate('billingInfo.deleteConfirm', { name: billingInfo.billingInfoName }))) return;
    this.billingInfoService.deleteBillingInformation(this.customer.id!, billingInfo.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.snackBar.open(this.t.translate('billingInfo.deleted'), '', { duration: 2000 });
        this.loadList();
      },
      error: () => this.snackBar.open(this.t.translate('billingInfo.failedDelete'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }

  protected close(): void {
    this.dialogRef.close();
  }
}

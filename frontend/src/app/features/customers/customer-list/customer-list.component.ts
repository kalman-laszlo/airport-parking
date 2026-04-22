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
import { CustomersService } from '../../../api/api/customers.service';
import { CustomerResponse } from '../../../api/model/customerResponse.model';
import { CustomerFormComponent } from '../customer-form/customer-form.component';
import { BillingInformationDialogComponent } from '../billing-information-dialog/billing-information-dialog.component';

@Component({
  selector: 'app-customer-list',
  imports: [MatTableModule, MatButtonModule, MatIconModule, MatPaginatorModule, MatProgressSpinnerModule, MatTooltipModule, TranslocoPipe],
  templateUrl: './customer-list.component.html',
  styleUrl: './customer-list.component.scss'
})
export class CustomerListComponent implements OnInit {
  private customersService = inject(CustomersService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);
  private t = inject(TranslocoService);
  private destroyRef = inject(DestroyRef);

  protected customers = signal<CustomerResponse[]>([]);
  protected loading = signal(false);
  protected totalElements = signal(0);
  protected pageIndex = signal(0);
  protected pageSize = signal(20);

  protected columns = ['name', 'email', 'phone', 'actions'];

  protected openBillingDialog(customer: CustomerResponse): void {
    this.dialog.open(BillingInformationDialogComponent, { width: '85vw', maxWidth: '1300px', data: { customer } });
  }

  ngOnInit(): void {
    this.loadCustomers();
  }

  protected loadCustomers(): void {
    this.loading.set(true);
    this.customersService.listCustomers(this.pageIndex(), this.pageSize()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.customers.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.snackBar.open(this.t.translate('customers.failedLoad'), this.t.translate('common.dismiss'), { duration: 3000 });
      }
    });
  }

  protected onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadCustomers();
  }

  protected openCreateDialog(): void {
    const ref = this.dialog.open(CustomerFormComponent, { width: '400px', data: {} });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.customersService.createCustomer(result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('customers.created'), '', { duration: 2000 });
            this.loadCustomers();
          },
          error: () => this.snackBar.open(this.t.translate('customers.failedCreate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected openEditDialog(customer: CustomerResponse): void {
    const ref = this.dialog.open(CustomerFormComponent, { width: '400px', data: { customer } });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.customersService.updateCustomer(customer.id!, result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('customers.updated'), '', { duration: 2000 });
            this.loadCustomers();
          },
          error: () => this.snackBar.open(this.t.translate('customers.failedUpdate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected deleteCustomer(customer: CustomerResponse): void {
    if (!confirm(this.t.translate('customers.deleteConfirm', { name: customer.name }))) return;
    this.customersService.deleteCustomer(customer.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.snackBar.open(this.t.translate('customers.deleted'), '', { duration: 2000 });
        this.loadCustomers();
      },
      error: () => this.snackBar.open(this.t.translate('customers.failedDelete'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }
}

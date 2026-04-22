import { Component, inject, signal, OnInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { ProductsService } from '../../../api/api/products.service';
import { ProductResponse } from '../../../api/model/productResponse.model';
import { ProductFormComponent } from '../product-form/product-form.component';

@Component({
  selector: 'app-product-list',
  imports: [
    MatTableModule, MatButtonModule, MatIconModule, MatPaginatorModule,
    MatProgressSpinnerModule, MatChipsModule, MatTooltipModule, DatePipe, DecimalPipe, TranslocoPipe
  ],
  templateUrl: './product-list.component.html',
  styleUrl: './product-list.component.scss'
})
export class ProductListComponent implements OnInit {
  private productsService = inject(ProductsService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);
  private t = inject(TranslocoService);
  private destroyRef = inject(DestroyRef);

  protected products = signal<ProductResponse[]>([]);
  protected loading = signal(false);
  protected totalElements = signal(0);
  protected pageIndex = signal(0);
  protected pageSize = signal(20);

  protected columns = ['name', 'unit', 'unitPrice', 'tierCount', 'availableFrom', 'availableTo', 'status', 'actions'];

  ngOnInit(): void {
    this.loadProducts();
  }

  protected loadProducts(): void {
    this.loading.set(true);
    this.productsService.listProducts(this.pageIndex(), this.pageSize()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: page => {
        this.products.set(page.content ?? []);
        this.totalElements.set(page.totalElements ?? 0);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.snackBar.open(this.t.translate('products.failedLoad'), this.t.translate('common.dismiss'), { duration: 3000 });
      }
    });
  }

  protected unitPrice(p: ProductResponse): number | null {
    const t = p.unitPrices?.find(t => t.amount === 1) ?? p.unitPrices?.[0];
    return t?.price ?? null;
  }

  protected isActive(p: ProductResponse): boolean {
    return !p.availableTo || new Date(p.availableTo) >= new Date();
  }

  protected onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadProducts();
  }

  protected openCreateDialog(): void {
    const ref = this.dialog.open(ProductFormComponent, { width: '500px', data: {} });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.productsService.createProduct(result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('products.created'), '', { duration: 2000 });
            this.loadProducts();
          },
          error: () => this.snackBar.open(this.t.translate('products.failedCreate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected openEditDialog(product: ProductResponse): void {
    const ref = this.dialog.open(ProductFormComponent, { width: '500px', data: { product } });
    ref.afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(result => {
      if (result) {
        this.productsService.updateProduct(product.id!, result).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: () => {
            this.snackBar.open(this.t.translate('products.updated'), '', { duration: 2000 });
            this.loadProducts();
          },
          error: () => this.snackBar.open(this.t.translate('products.failedUpdate'), this.t.translate('common.dismiss'), { duration: 3000 })
        });
      }
    });
  }

  protected deleteProduct(product: ProductResponse): void {
    if (!confirm(this.t.translate('products.deleteConfirm', { name: product.name }))) return;
    this.productsService.deleteProduct(product.id!).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.snackBar.open(this.t.translate('products.deleted'), '', { duration: 2000 });
        this.loadProducts();
      },
      error: () => this.snackBar.open(this.t.translate('products.failedDelete'), this.t.translate('common.dismiss'), { duration: 3000 })
    });
  }
}

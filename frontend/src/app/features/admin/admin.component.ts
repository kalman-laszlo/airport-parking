import { Component, inject, OnInit, signal, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { AdminService } from '../../api/api/admin.service';
import { InviteResponse } from '../../api/model/inviteResponse.model';

@Component({
  selector: 'app-admin',
  imports: [ReactiveFormsModule, DatePipe, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, MatTableModule, MatChipsModule, MatTooltipModule, TranslocoPipe],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent implements OnInit {
  private adminService = inject(AdminService);
  private fb = inject(FormBuilder);
  private t = inject(TranslocoService);
  private destroyRef = inject(DestroyRef);

  invites = signal<InviteResponse[]>([]);
  loading = signal(false);
  errorMessage = signal('');
  successMessage = signal('');
  columns = ['email', 'status', 'expiresAt', 'usedAt', 'actions'];

  form = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    expiresInDays: [7, [Validators.required, Validators.min(1), Validators.max(90)]]
  });

  get emailCtrl() { return this.form.get('email')!; }
  get daysCtrl() { return this.form.get('expiresInDays')!; }

  ngOnInit(): void {
    this.loadInvites();
  }

  loadInvites(): void {
    this.adminService.listInvites().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: invites => this.invites.set(invites),
      error: () => this.errorMessage.set(this.t.translate('admin.failedLoad'))
    });
  }

  createInvite(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.errorMessage.set('');

    const { email, expiresInDays } = this.form.value;
    this.adminService.createInvite({ email: email!, expiresInDays: expiresInDays! }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (invite) => {
        this.invites.update(list => [invite, ...list]);
        this.form.reset({ expiresInDays: 7 });
        this.successMessage.set(this.t.translate('admin.inviteCreated', { email: invite.email }));
        this.loading.set(false);
        setTimeout(() => this.successMessage.set(''), 3000);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? this.t.translate('admin.failedCreate'));
        this.loading.set(false);
      }
    });
  }

  revokeInvite(token: string): void {
    this.adminService.revokeInvite(token).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.invites.update(list => list.filter(i => i.token !== token));
        this.successMessage.set(this.t.translate('admin.revoked'));
        setTimeout(() => this.successMessage.set(''), 3000);
      },
      error: () => this.errorMessage.set(this.t.translate('admin.failedRevoke'))
    });
  }

  inviteStatus(invite: InviteResponse): string {
    if (invite.usedAt) return this.t.translate('admin.statusUsed');
    if (new Date(invite.expiresAt!) < new Date()) return this.t.translate('admin.statusExpired');
    return this.t.translate('admin.statusPending');
  }

  isPending(invite: InviteResponse): boolean {
    return !invite.usedAt && new Date(invite.expiresAt!) >= new Date();
  }
}

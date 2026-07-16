import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { JsonPipe } from '@angular/common';
import { TransferApiService } from '../../shared/services/transfer-api.service';
import { TransferDto } from '../../shared/models/transfer.model';
import {
  differentAccountsValidator,
  positiveAmountValidator,
} from '../reactive-forms/validators/transfer.validators';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';

@Component({
  selector: 'app-create-transfer',
  standalone: true,
  imports: [ReactiveFormsModule, JsonPipe, ErrorBannerComponent],
  template: `
    <h3>Create transfer</h3>
    <p class="lead">POST to transaction-service on Core Path port 8082.</p>

    <form [formGroup]="form" (ngSubmit)="submit()" class="panel">
      <label>
        From
        <input type="number" formControlName="fromAccountId" />
      </label>
      <label>
        To
        <input type="number" formControlName="toAccountId" />
      </label>
      <label>
        Amount
        <input type="number" formControlName="amount" step="0.01" />
      </label>
      <button type="submit" [disabled]="form.invalid || submitting">Transfer</button>
    </form>

    @if (error) {
      <app-error-banner [message]="error" />
    }
    @if (result) {
      <pre>{{ result | json }}</pre>
    }
  `,
  styles: [
    `
      .lead {
        color: #475569;
        font-size: 0.875rem;
      }

      .panel {
        background: #f8fafc;
        border: 1px solid #e2e8f0;
        border-radius: 8px;
        padding: 1rem;
      }

      label {
        display: block;
        margin-bottom: 0.75rem;
      }

      input {
        display: block;
        margin-top: 0.25rem;
        padding: 0.35rem 0.5rem;
        width: 100%;
        max-width: 220px;
      }

      pre {
        background: #0f172a;
        border-radius: 6px;
        color: #e2e8f0;
        overflow: auto;
        padding: 0.75rem;
      }
    `,
  ],
})
export class CreateTransferComponent {
  private readonly fb = inject(FormBuilder);
  private readonly transferApi = inject(TransferApiService);

  submitting = false;
  error: string | null = null;
  result: TransferDto | null = null;

  readonly form = this.fb.nonNullable.group(
    {
      fromAccountId: [1, [Validators.required, Validators.min(1)]],
      toAccountId: [2, [Validators.required, Validators.min(1)]],
      amount: [1, [Validators.required, Validators.min(0.01)]],
    },
    { validators: [differentAccountsValidator(), positiveAmountValidator()] }
  );

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.error = null;
    this.result = null;

    this.transferApi.create(this.form.getRawValue()).subscribe({
      next: (transfer) => {
        this.result = transfer;
        this.submitting = false;
      },
      error: (err) => {
        this.error = err.error?.message ?? err.message ?? 'Transfer failed';
        this.submitting = false;
      },
    });
  }
}

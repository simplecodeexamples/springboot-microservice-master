import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { JsonPipe } from '@angular/common';
import { TransferApiService } from '../../shared/services/transfer-api.service';
import { TransferDto } from '../../shared/models/transfer.model';
import {
  differentAccountsValidator,
  positiveAmountValidator,
} from './validators/transfer.validators';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';

@Component({
  selector: 'app-transfer-form',
  standalone: true,
  imports: [ReactiveFormsModule, JsonPipe, ErrorBannerComponent],
  template: `
    <h2>Reactive Forms</h2>
    <p class="lead">
      Transfer form with built-in and custom validators mirroring backend
      <code>CreateTransferRequest</code>.
    </p>

    <form [formGroup]="form" (ngSubmit)="submit()" class="panel">
      <label>
        From account id
        <input type="number" formControlName="fromAccountId" />
      </label>
      @if (form.controls.fromAccountId.touched && form.controls.fromAccountId.invalid) {
        <p class="field-error">From account is required.</p>
      }

      <label>
        To account id
        <input type="number" formControlName="toAccountId" />
      </label>
      @if (form.controls.toAccountId.touched && form.controls.toAccountId.invalid) {
        <p class="field-error">To account is required.</p>
      }

      <label>
        Amount
        <input type="number" formControlName="amount" step="0.01" />
      </label>
      @if (form.controls.amount.touched && form.controls.amount.hasError('min')) {
        <p class="field-error">Amount must be greater than zero.</p>
      }

      @if (form.hasError('sameAccount') && form.touched) {
        <p class="field-error">From and to accounts must differ.</p>
      }
      @if (form.hasError('positiveAmount') && form.touched) {
        <p class="field-error">Amount must be positive.</p>
      }

      <button type="submit" [disabled]="form.invalid || submitting">Create transfer</button>
    </form>

    @if (apiError) {
      <app-error-banner [message]="apiError" />
    }
    @if (result) {
      <pre>{{ result | json }}</pre>
    }

    <p class="hint">See <code>docs/05-reactive-forms.md</code>.</p>
  `,
  styles: [
    `
      .lead {
        color: #475569;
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
        max-width: 260px;
      }

      .field-error {
        color: #b91c1c;
        font-size: 0.875rem;
        margin: -0.35rem 0 0.5rem;
      }

      pre {
        background: #0f172a;
        border-radius: 6px;
        color: #e2e8f0;
        overflow: auto;
        padding: 0.75rem;
      }

      .hint {
        color: #64748b;
        font-size: 0.875rem;
      }
    `,
  ],
})
export class TransferFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly transferApi = inject(TransferApiService);

  submitting = false;
  apiError: string | null = null;
  result: TransferDto | null = null;

  readonly form = this.fb.nonNullable.group(
    {
      fromAccountId: [1, [Validators.required, Validators.min(1)]],
      toAccountId: [2, [Validators.required, Validators.min(1)]],
      amount: [10, [Validators.required, Validators.min(0.01)]],
    },
    { validators: [differentAccountsValidator(), positiveAmountValidator()] }
  );

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.apiError = null;
    this.result = null;

    this.transferApi.create(this.form.getRawValue()).subscribe({
      next: (transfer) => {
        this.result = transfer;
        this.submitting = false;
      },
      error: (err) => {
        this.apiError = err.error?.message ?? err.message ?? 'Transfer failed';
        this.submitting = false;
      },
    });
  }
}

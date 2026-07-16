import { Component, inject } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { AccountApiService } from '../../shared/services/account-api.service';
import { AccountDto } from '../../shared/models/account.model';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';

@Component({
  selector: 'app-account-list',
  standalone: true,
  imports: [DecimalPipe, LoadingSpinnerComponent, ErrorBannerComponent],
  template: `
    <h3>Accounts for customer {{ customerId }}</h3>
    <label>
      Customer id
      <input type="number" [value]="customerId" (change)="onCustomerChange($event)" min="1" />
    </label>

    @if (loading) {
      <app-loading-spinner />
    }
    @if (error) {
      <app-error-banner [message]="error" />
    }
    @if (!loading && accounts.length === 0 && !error) {
      <p>No accounts found. Create one via HTTP Basics or POST below.</p>
    }
    @if (accounts.length) {
      <ul class="list">
        @for (account of accounts; track account.id) {
          <li>
            #{{ account.id }} — balance {{ account.balance | number: '1.2-2' }} ({{ account.status }})
          </li>
        }
      </ul>
    }
  `,
  styles: [
    `
      label {
        display: block;
        margin-bottom: 0.75rem;
      }

      input {
        display: block;
        margin-top: 0.25rem;
        padding: 0.35rem 0.5rem;
        width: 120px;
      }

      .list {
        margin: 0;
        padding-left: 1.25rem;
      }
    `,
  ],
})
export class AccountListComponent {
  private readonly accountApi = inject(AccountApiService);

  customerId = 1;
  loading = false;
  error: string | null = null;
  accounts: AccountDto[] = [];

  constructor() {
    this.load();
  }

  onCustomerChange(event: Event): void {
    const value = Number((event.target as HTMLInputElement).value);
    if (!Number.isNaN(value) && value > 0) {
      this.customerId = value;
      this.load();
    }
  }

  load(): void {
    this.loading = true;
    this.error = null;

    this.accountApi.listByCustomer(this.customerId).subscribe({
      next: (accounts) => {
        this.accounts = accounts;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message ?? err.message ?? 'Failed to load accounts';
        this.loading = false;
      },
    });
  }
}

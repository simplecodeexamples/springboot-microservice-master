import { Component, inject } from '@angular/core';
import { JsonPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AccountApiService } from '../../shared/services/account-api.service';
import { AccountDto, CreateAccountRequest } from '../../shared/models/account.model';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';

@Component({
  selector: 'app-http-basics',
  standalone: true,
  imports: [FormsModule, JsonPipe, LoadingSpinnerComponent, ErrorBannerComponent],
  template: `
    <h2>HTTP Basics</h2>
    <p class="lead">
      Demonstrates <strong>GET</strong> and <strong>POST</strong> with <code>HttpClient</code>
      against account-service (Core Path port 8081).
    </p>

    <section class="panel">
      <h3>GET account by id</h3>
      <label>
        Account id
        <input type="number" [(ngModel)]="accountId" min="1" />
      </label>
      <button type="button" (click)="loadAccount()" [disabled]="loadingGet">Fetch</button>

      @if (loadingGet) {
        <app-loading-spinner />
      }
      @if (getError) {
        <app-error-banner [message]="getError" />
      }
      @if (fetchedAccount) {
        <pre>{{ fetchedAccount | json }}</pre>
      }
    </section>

    <section class="panel">
      <h3>POST create account</h3>
      <label>
        Customer id
        <input type="number" [(ngModel)]="createRequest.customerId" min="1" />
      </label>
      <label>
        Initial balance
        <input type="number" [(ngModel)]="createRequest.initialBalance" min="0" step="0.01" />
      </label>
      <button type="button" (click)="createAccount()" [disabled]="loadingPost">Create</button>

      @if (loadingPost) {
        <app-loading-spinner />
      }
      @if (postError) {
        <app-error-banner [message]="postError" />
      }
      @if (createdAccount) {
        <pre>{{ createdAccount | json }}</pre>
      }
    </section>

    <p class="hint">
      See
      <a href="https://angular.dev/guide/http" target="_blank" rel="noopener">Angular HttpClient guide</a>
      and local doc <code>docs/02-http-client-and-interceptors.md</code>.
    </p>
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
        margin-bottom: 1rem;
        padding: 1rem;
      }

      label {
        display: block;
        margin-bottom: 0.5rem;
      }

      input {
        display: block;
        margin-top: 0.25rem;
        padding: 0.35rem 0.5rem;
        width: 100%;
        max-width: 220px;
      }

      button {
        margin-top: 0.5rem;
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
export class HttpBasicsComponent {
  private readonly accountApi = inject(AccountApiService);

  accountId = 1;
  createRequest: CreateAccountRequest = { customerId: 1, initialBalance: 100 };

  loadingGet = false;
  loadingPost = false;
  getError: string | null = null;
  postError: string | null = null;
  fetchedAccount: AccountDto | null = null;
  createdAccount: AccountDto | null = null;

  loadAccount(): void {
    this.loadingGet = true;
    this.getError = null;
    this.fetchedAccount = null;

    this.accountApi.getById(this.accountId).subscribe({
      next: (account) => {
        this.fetchedAccount = account;
        this.loadingGet = false;
      },
      error: (err) => {
        this.getError = err.error?.message ?? err.message ?? 'Request failed';
        this.loadingGet = false;
      },
    });
  }

  createAccount(): void {
    this.loadingPost = true;
    this.postError = null;
    this.createdAccount = null;

    this.accountApi.create(this.createRequest).subscribe({
      next: (account) => {
        this.createdAccount = account;
        this.loadingPost = false;
      },
      error: (err) => {
        this.postError = err.error?.message ?? err.message ?? 'Request failed';
        this.loadingPost = false;
      },
    });
  }
}

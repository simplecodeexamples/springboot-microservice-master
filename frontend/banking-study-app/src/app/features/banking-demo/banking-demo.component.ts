import { Component } from '@angular/core';
import { AccountListComponent } from './account-list.component';
import { CreateTransferComponent } from './create-transfer.component';

@Component({
  selector: 'app-banking-demo',
  standalone: true,
  imports: [AccountListComponent, CreateTransferComponent],
  template: `
    <h2>Banking Demo</h2>
    <p class="lead">
      Minimal Core Path UI: list accounts from account-service and create a transfer via
      transaction-service. Start backend with standalone profiles (ports 8081–8082).
    </p>

    <app-account-list />
    <hr />
    <app-create-transfer />

    <p class="hint">Walkthrough: <code>docs/06-banking-demo-walkthrough.md</code></p>
  `,
  styles: [
    `
      .lead {
        color: #475569;
      }

      hr {
        border: 0;
        border-top: 1px solid #e2e8f0;
        margin: 1.5rem 0;
      }

      .hint {
        color: #64748b;
        font-size: 0.875rem;
      }
    `,
  ],
})
export class BankingDemoComponent {}

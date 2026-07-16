import { Component, inject } from '@angular/core';
import { JsonPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { MeResponse } from '../../shared/models/auth.model';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-protected',
  standalone: true,
  imports: [RouterLink, JsonPipe, ErrorBannerComponent, LoadingSpinnerComponent],
  template: `
    <h2>Protected page</h2>
    <p class="lead">
      This route uses <code>canActivate</code> with <code>authGuard</code>. The JWT interceptor
      attaches your token to <code>/api/v1/auth/me</code>.
    </p>

    @if (loading) {
      <app-loading-spinner />
    }
    @if (error) {
      <app-error-banner [message]="error" />
    }
    @if (profile) {
      <pre>{{ profile | json }}</pre>
    }

    <button type="button" (click)="logout()">Logout</button>
    <p><a routerLink="/route-guards/login">Back to login</a></p>
  `,
  styles: [
    `
      .lead {
        color: #475569;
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
export class ProtectedComponent {
  private readonly auth = inject(AuthService);

  loading = true;
  error: string | null = null;
  profile: MeResponse | null = null;

  constructor() {
    this.auth.me().subscribe({
      next: (profile) => {
        this.profile = profile;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message ?? 'Could not load profile';
        this.loading = false;
      },
    });
  }

  logout(): void {
    this.auth.logout();
    this.profile = null;
    this.error = 'Logged out — token cleared from localStorage.';
  }
}

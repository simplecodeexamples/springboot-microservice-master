import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ErrorBannerComponent],
  template: `
    <h2>Login (Route Guards module)</h2>
    <p class="lead">
      Authenticates against identity-service and stores JWT for the interceptor.
      Default dev credentials: <code>user</code> / <code>password</code>.
    </p>

    <form [formGroup]="form" (ngSubmit)="submit()" class="panel">
      <label>
        Username
        <input type="text" formControlName="username" autocomplete="username" />
      </label>
      <label>
        Password
        <input type="password" formControlName="password" autocomplete="current-password" />
      </label>
      <button type="submit" [disabled]="form.invalid || submitting">Login</button>
    </form>

    @if (error) {
      <app-error-banner [message]="error" />
    }

    <p><a routerLink="/route-guards/protected">Try protected route without login</a></p>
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
        max-width: 360px;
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
      }
    `,
  ],
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  submitting = false;
  error: string | null = null;

  readonly form = this.fb.nonNullable.group({
    username: ['user', Validators.required],
    password: ['password', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) {
      return;
    }

    this.submitting = true;
    this.error = null;

    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => {
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') ?? '/route-guards/protected';
        void this.router.navigateByUrl(returnUrl);
        this.submitting = false;
      },
      error: (err) => {
        this.error = err.error?.message ?? 'Login failed';
        this.submitting = false;
      },
    });
  }
}

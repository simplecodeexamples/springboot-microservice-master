import { Component, inject } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import {
  Subject,
  catchError,
  debounceTime,
  distinctUntilChanged,
  of,
  shareReplay,
  switchMap,
  tap,
} from 'rxjs';
import { AsyncPipe, JsonPipe } from '@angular/common';
import { AccountApiService } from '../../shared/services/account-api.service';
import { AccountDto } from '../../shared/models/account.model';
import { ErrorBannerComponent } from '../../shared/components/error-banner/error-banner.component';

@Component({
  selector: 'app-rxjs-patterns',
  standalone: true,
  imports: [ReactiveFormsModule, AsyncPipe, JsonPipe, ErrorBannerComponent],
  template: `
    <h2>RxJS Patterns</h2>
    <p class="lead">
      Live demos of <code>switchMap</code>, <code>catchError</code>, and <code>shareReplay</code>
      — common interview topics when building Angular apps.
    </p>

    <section class="panel">
      <h3>switchMap — cancel stale searches</h3>
      <p>Type an account id. Each keystroke triggers a search; older HTTP calls are cancelled.</p>
      <input type="text" [formControl]="searchControl" placeholder="Account id" />

      @if (searchError$ | async; as searchError) {
        <app-error-banner [message]="searchError" />
      }

      @if (searchResult$ | async; as result) {
        <pre>{{ result | json }}</pre>
      }
    </section>

    <section class="panel">
      <h3>shareReplay — cache the last successful response</h3>
      <p>Two subscribers share one HTTP call (open devtools Network tab and click reload).</p>
      <button type="button" (click)="reloadShared()">Reload shared stream</button>
      <button type="button" (click)="logSharedSnapshot()">Log cached value</button>
      @if (sharedAccounts$ | async; as accounts) {
        <pre>{{ accounts | json }}</pre>
      }
    </section>

    <p class="hint">Read <code>docs/03-rxjs-for-interviews.md</code> for cold vs hot observables.</p>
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

      input {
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

      .hint {
        color: #64748b;
        font-size: 0.875rem;
      }
    `,
  ],
})
export class RxjsPatternsComponent {
  private readonly accountApi = inject(AccountApiService);
  private readonly sharedReload$ = new Subject<void>();

  readonly searchControl = new FormControl('', { nonNullable: true });

  readonly searchResult$ = this.searchControl.valueChanges.pipe(
    debounceTime(300),
    distinctUntilChanged(),
    switchMap((value) => {
      const id = Number(value);
      if (!value || Number.isNaN(id) || id < 1) {
        return of(null as AccountDto | null);
      }
      return this.accountApi.getById(id).pipe(
        catchError((err) => {
          this.searchErrorSubject.next(err.error?.message ?? 'Account not found');
          return of(null);
        }),
        tap(() => this.searchErrorSubject.next(null))
      );
    })
  );

  private readonly searchErrorSubject = new Subject<string | null>();
  readonly searchError$ = this.searchErrorSubject.asObservable();

  readonly sharedAccounts$ = this.sharedReload$.pipe(
    switchMap(() =>
      this.accountApi.listByCustomer(1).pipe(
        catchError(() => of([] as AccountDto[])),
        shareReplay({ bufferSize: 1, refCount: true })
      )
    )
  );

  private sharedSnapshot: AccountDto[] | null = null;

  constructor() {
    this.sharedReload$.next();
    this.sharedAccounts$.subscribe((accounts) => {
      this.sharedSnapshot = accounts;
    });
  }

  reloadShared(): void {
    this.sharedReload$.next();
  }

  logSharedSnapshot(): void {
    console.log('[shareReplay demo] cached accounts:', this.sharedSnapshot);
  }
}

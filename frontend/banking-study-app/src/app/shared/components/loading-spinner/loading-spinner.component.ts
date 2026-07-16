import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  template: `<p class="spinner" role="status">Loading…</p>`,
  styles: [
    `
      .spinner {
        color: #475569;
        font-style: italic;
      }
    `,
  ],
})
export class LoadingSpinnerComponent {
  @Input() label = 'Loading…';
}

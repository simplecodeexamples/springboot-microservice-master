import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-error-banner',
  standalone: true,
  template: `<p class="error" role="alert">{{ message }}</p>`,
  styles: [
    `
      .error {
        background: #fef2f2;
        border: 1px solid #fecaca;
        border-radius: 6px;
        color: #b91c1c;
        padding: 0.75rem 1rem;
      }
    `,
  ],
})
export class ErrorBannerComponent {
  @Input({ required: true }) message!: string;
}

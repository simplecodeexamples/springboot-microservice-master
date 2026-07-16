import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <section class="hero">
      <h1>Banking Study App</h1>
      <p>
        Tutorial-style Angular modules for interview prep. Each route teaches one concept and
        links to docs in <code>frontend/banking-study-app/docs/</code>.
      </p>
    </section>

    <nav class="nav">
      @for (item of modules; track item.path) {
        <a [routerLink]="item.path" routerLinkActive="active">{{ item.label }}</a>
      }
    </nav>

    <section class="content">
      <router-outlet />
    </section>
  `,
  styles: [
    `
      :host {
        display: block;
        max-width: 960px;
        margin: 0 auto;
        padding: 1.5rem;
      }

      .hero h1 {
        margin: 0 0 0.5rem;
        font-size: 1.75rem;
      }

      .hero p {
        margin: 0;
        color: #475569;
        line-height: 1.5;
      }

      .nav {
        display: flex;
        flex-wrap: wrap;
        gap: 0.5rem;
        margin: 1.25rem 0;
      }

      .nav a {
        border: 1px solid #cbd5e1;
        border-radius: 999px;
        color: #0f172a;
        font-size: 0.875rem;
        padding: 0.35rem 0.85rem;
        text-decoration: none;
      }

      .nav a.active,
      .nav a:hover {
        background: #eff6ff;
        border-color: #93c5fd;
      }

      .content {
        border-top: 1px solid #e2e8f0;
        padding-top: 1rem;
      }
    `,
  ],
})
export class HomeComponent {
  readonly modules = [
    { path: '/http-basics', label: 'HTTP Basics' },
    { path: '/rxjs-patterns', label: 'RxJS Patterns' },
    { path: '/reactive-forms', label: 'Reactive Forms' },
    { path: '/route-guards', label: 'Route Guards' },
    { path: '/banking-demo', label: 'Banking Demo' },
  ];
}

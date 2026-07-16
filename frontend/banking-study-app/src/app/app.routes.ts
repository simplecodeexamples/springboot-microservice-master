import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';

export const routes: Routes = [
  {
    path: '',
    component: HomeComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'http-basics' },
      {
        path: 'http-basics',
        loadChildren: () =>
          import('./features/http-basics/http-basics.routes').then((m) => m.HTTP_BASICS_ROUTES),
      },
      {
        path: 'rxjs-patterns',
        loadChildren: () =>
          import('./features/rxjs-patterns/rxjs-patterns.routes').then((m) => m.RXJS_PATTERNS_ROUTES),
      },
      {
        path: 'reactive-forms',
        loadChildren: () =>
          import('./features/reactive-forms/reactive-forms.routes').then((m) => m.REACTIVE_FORMS_ROUTES),
      },
      {
        path: 'route-guards',
        loadChildren: () =>
          import('./features/route-guards/route-guards.routes').then((m) => m.ROUTE_GUARDS_ROUTES),
      },
      {
        path: 'banking-demo',
        loadChildren: () =>
          import('./features/banking-demo/banking-demo.routes').then((m) => m.BANKING_DEMO_ROUTES),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];

import { Routes } from '@angular/router';
import { authGuard } from '../../core/auth/auth.guard';
import { LoginComponent } from './login.component';
import { ProtectedComponent } from './protected.component';

export const ROUTE_GUARDS_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', component: LoginComponent },
  {
    path: 'protected',
    component: ProtectedComponent,
    canActivate: [authGuard],
  },
];

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { ApiConfigService } from '../api-config.service';
import { LoginRequest, LoginResponse, MeResponse } from '../../shared/models/auth.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiConfigService);
  private readonly tokenStorage = inject(TokenStorageService);

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(this.api.authPath('/login'), request).pipe(
      tap((response) => this.tokenStorage.setToken(response.accessToken))
    );
  }

  me(): Observable<MeResponse> {
    return this.http.get<MeResponse>(this.api.authPath('/me'));
  }

  logout(): void {
    this.tokenStorage.clearToken();
  }

  isAuthenticated(): boolean {
    return this.tokenStorage.isLoggedIn();
  }
}

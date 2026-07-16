import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../core/api-config.service';
import { AccountDto, CreateAccountRequest } from '../models/account.model';

@Injectable({ providedIn: 'root' })
export class AccountApiService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiConfigService);

  getById(id: number): Observable<AccountDto> {
    return this.http.get<AccountDto>(this.api.accountsPath(`/${id}`));
  }

  listByCustomer(customerId: number): Observable<AccountDto[]> {
    const params = new HttpParams().set('customerId', customerId);
    return this.http.get<AccountDto[]>(this.api.accountsPath(), { params });
  }

  create(request: CreateAccountRequest): Observable<AccountDto> {
    return this.http.post<AccountDto>(this.api.accountsPath(), request);
  }
}

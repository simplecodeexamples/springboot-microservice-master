import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../core/api-config.service';
import { CreateTransferRequest, TransferDto } from '../models/transfer.model';

@Injectable({ providedIn: 'root' })
export class TransferApiService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiConfigService);

  create(request: CreateTransferRequest): Observable<TransferDto> {
    return this.http.post<TransferDto>(this.api.transfersPath(), request);
  }
}

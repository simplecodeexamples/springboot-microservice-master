import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ApiConfigService {
  readonly mode = environment.mode;
  readonly accountBaseUrl = environment.accountServiceUrl;
  readonly transactionBaseUrl = environment.transactionServiceUrl;
  readonly notificationBaseUrl = environment.notificationServiceUrl;
  readonly identityBaseUrl = environment.identityServiceUrl;
  readonly gatewayUrl = environment.gatewayUrl;

  accountsPath(path = ''): string {
    return `${this.accountBaseUrl}/api/v1/accounts${path}`;
  }

  transfersPath(path = ''): string {
    return `${this.transactionBaseUrl}/api/v1/transfers${path}`;
  }

  authPath(path = ''): string {
    return `${this.identityBaseUrl}/api/v1/auth${path}`;
  }
}

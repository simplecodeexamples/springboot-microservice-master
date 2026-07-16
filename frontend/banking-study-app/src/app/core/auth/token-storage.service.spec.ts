import { TestBed } from '@angular/core/testing';
import { TokenStorageService } from './token-storage.service';

describe('TokenStorageService', () => {
  let service: TokenStorageService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({});
    service = TestBed.inject(TokenStorageService);
  });

  it('stores and clears token', () => {
    expect(service.isLoggedIn()).toBeFalse();
    service.setToken('abc');
    expect(service.getToken()).toBe('abc');
    expect(service.isLoggedIn()).toBeTrue();
    service.clearToken();
    expect(service.isLoggedIn()).toBeFalse();
  });
});

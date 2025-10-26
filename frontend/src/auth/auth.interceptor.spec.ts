import { TestBed } from '@angular/core/testing';
import {HttpHandler, HttpRequest} from '@angular/common/http';

import { AuthInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  const interceptor = (req: HttpRequest<any>, next: HttpHandler) =>
    TestBed.runInInjectionContext(() => (new AuthInterceptor).intercept(req, next));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(interceptor).toBeTruthy();
  });
});

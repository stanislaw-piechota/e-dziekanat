import { HttpInterceptorFn } from '@angular/common/http';

export const exampleFunctionalInterceptor: HttpInterceptorFn =
  (req, next) => {
  return next(req);
};

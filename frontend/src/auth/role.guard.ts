import {
  ActivatedRouteSnapshot,
  CanActivate,
  Router,
  RouterStateSnapshot, UrlTree
} from '@angular/router';
import {inject, Injectable} from '@angular/core';
import {StorageService} from '../services/storage.service';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: "root"
})
export class RoleGuard implements CanActivate {
  private tokenStorage = inject(StorageService)
  private router = inject(Router)

  canActivate(route: ActivatedRouteSnapshot,
              state: RouterStateSnapshot): Observable<boolean | UrlTree> | Promise<boolean | UrlTree> | boolean | UrlTree {

    const currentRole = this.tokenStorage.getRole()
    const allowedRoles: string[] = route.data['role']

    if (allowedRoles.includes(currentRole))
      return true

    this.router.navigateByUrl("").then()
    return false;
  }
}

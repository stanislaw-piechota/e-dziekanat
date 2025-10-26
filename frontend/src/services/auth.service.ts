import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import {LoginInfo} from '../types/login-info';
import JwtResponse from '../types/jwt-response';
import {StorageService} from './storage.service';
import {Router} from '@angular/router';
import Student from '../types/student';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private baseApiUrl = 'http://localhost:8080/auth';
  private loginUrl = `${this.baseApiUrl}/signin`

  constructor(
    private http: HttpClient,
    private tokenStorageService: StorageService,
    private router: Router
  ) {}

  login(credentials: LoginInfo): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(this.loginUrl, credentials)
  }

  logOut() {
    this.tokenStorageService.signOut()
    this.router.navigateByUrl("").then()
  }

  public registerStudent(data: any): Observable<any> {
    return this.http.post<any>(`${this.baseApiUrl}/signup/student`, data)
  }

  public registerTeacher(data: any): Observable<any> {
    return this.http.post<any>(`${this.baseApiUrl}/signup/teacher`, data)
  }

  isTeacher() {
    return this.tokenStorageService.getRole() === "ROLE_TEACHER"
  }

  isAdmin() {
    return this.tokenStorageService.getRole() === "ROLE_ADMIN"
  }
}

import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import Student from '../types/student';
import {StorageService} from './storage.service';

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  studentUrl = 'http://localhost:8080/student'

  constructor(private http: HttpClient, private tokenService: StorageService) {}

  public getStudent(): Observable<Student> {
    return this.http.post<Student>(this.studentUrl, {})
  }

  public getStudents(): Observable<Student[]> {
    return this.http.post<Student[]>(`${this.studentUrl}/all`, {})
  }

  public deleteStudent(id: number): Observable<any> {
    return this.http.delete<any>(`${this.studentUrl}/${id}`, {})
  }

  public updateStudent(id: number, data: any): Observable<any> {
    return this.http.put<any>(`${this.studentUrl}/${id}`, data)
  }
}

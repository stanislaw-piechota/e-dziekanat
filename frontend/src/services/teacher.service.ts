import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {StorageService} from './storage.service';
import {Observable} from 'rxjs';
import Teacher from '../types/teacher';

@Injectable({
  providedIn: 'root'
})
export class TeacherService {
  teacherUrl = 'http://localhost:8080/teacher'

  constructor(private http: HttpClient, private tokenService: StorageService) {}

  public getTeacher(): Observable<Teacher> {
    return this.http.post<Teacher>(this.teacherUrl, {})
  }

  public getAllTeachers(): Observable<Teacher[]> {
    return this.http.get<Teacher[]>(`${this.teacherUrl}/all`, {})
  }

  public deleteTeacher(id: number): Observable<any> {
    return this.http.delete<any>(`${this.teacherUrl}/${id}`, {})
  }

  public updateTeacher(id: number, data: any): Observable<Teacher> {
    return this.http.put<Teacher>(`${this.teacherUrl}/${id}`, data)
  }
}

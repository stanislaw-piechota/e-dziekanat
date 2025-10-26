import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import Subject from '../types/subject';
import Student from '../types/student';
import AddGradeProps from '../types/add-grade-props';
import Grade from '../types/grade';
import MessageResponse from '../types/message-response';
import {Router} from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class SubjectService {
  subjectUrl = 'http://localhost:8080/subject'
  gradeUrl = 'http://localhost:8080/grade'

  private router = inject(Router)
  private httpClient = inject(HttpClient)

  public getSubject(id: number): Observable<Subject> {
    return this.httpClient.post<Subject>(`${this.subjectUrl}/${id}`, {})
  }

  public getAllSubjects(): Observable<Subject[]> {
    return this.httpClient.get<Subject[]>(`${this.subjectUrl}/all`, {})
  }

  public removeStudent(subjectId: number, studentId: number): Observable<MessageResponse>{
    return this.httpClient.delete<MessageResponse>(`${this.subjectUrl}/${subjectId}/student/${studentId}`, {})
  }

  public assignTeacher(subjectId: number, teacherId: number): Observable<Subject>{
    return this.httpClient.put<Subject>(`${this.subjectUrl}/${subjectId}/teacher/${teacherId}`, {})
  }

  public removeTeacher(subjectId: number, teacherId: number): Observable<MessageResponse>{
    return this.httpClient.delete<MessageResponse>(`${this.subjectUrl}/${subjectId}/teacher/${teacherId}`, {})
  }

  public assignStudent(subjectId: number, studentId: number): Observable<Subject>{
    return this.httpClient.put<Subject>(`${this.subjectUrl}/${subjectId}/student/${studentId}`, {})
  }

  public addGrade(subject: Subject, student: Student, data: AddGradeProps): Observable<Grade> {
    return this.httpClient.post<Grade>(`${this.subjectUrl}/${subject.id}/student/${student.id}/add`, data);
  }

  public modifyGrade(gradeId: number, data: AddGradeProps): Observable<Grade>{
    return this.httpClient.put<Grade>(`${this.gradeUrl}/${gradeId}`, data)
  }

  public deleteGrade(gradeId: number): Observable<any>{
    return this.httpClient.delete<Grade>(`${this.gradeUrl}/${gradeId}`, {})
  }

  public reloadComponent() {
    const currentUrl = this.router.url;
    this.router.navigateByUrl('/', { skipLocationChange: true }).then(() => {
      this.router.navigate([currentUrl]).then();
    });
  }
}

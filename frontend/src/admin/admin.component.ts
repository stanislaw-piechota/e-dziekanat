import {Component, inject, OnInit, ViewChild} from '@angular/core';
import {StorageService} from '../services/storage.service';
import {Tab, TabList, TabPanel, TabPanels, Tabs} from 'primeng/tabs';
import {SubjectService} from '../services/subject.service';
import {TeacherService} from '../services/teacher.service';
import {StudentService} from '../services/student.service';
import Student from '../types/student';
import Teacher from '../types/teacher';
import Subject from '../types/subject';
import {AuthService} from '../services/auth.service';
import {Card} from 'primeng/card';
import {FilterComponent} from '../filter/filter.component';
import {RouterLink} from '@angular/router';
import {NgForOf, NgIf} from '@angular/common';
import {Tooltip} from 'primeng/tooltip';
import {MatIcon} from '@angular/material/icon';
import {TableModule} from 'primeng/table';
import {RegisterDialogComponent} from './register-dialog/register-dialog.component';
import {Observable} from 'rxjs';

@Component({
  selector: 'app-admin',
  imports: [
    Tab,
    TabList,
    Tabs,
    TabPanels,
    TabPanel,
    Card,
    FilterComponent,
    RouterLink,
    NgIf,
    MatIcon,
    Tooltip,
    TableModule,
    NgForOf,
    RegisterDialogComponent
  ],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css'
})
export class AdminComponent implements OnInit {
  students!: Student[]
  teachers!: Teacher[]
  subjects!: Subject[]

  private storageService = inject(StorageService)
  private teacherService = inject(TeacherService)
  private studentService = inject(StudentService)
  private subjectService = inject(SubjectService)
  private authService = inject(AuthService)

  tabIndex: number = this.storageService.getTabIndex()

  onTabChange(index: any) {
    this.storageService.saveTabIndex(index)
    this.tabIndex = index
  }

  logOut() {
    this.authService.logOut()
  }

  ngOnInit() {
    this.storageService.saveTabIndex(0)
    this.tabIndex = 0
    this.getSubjects()
    this.getStudents()
    this.getTeachers()
  }

  getSubjects() {
    this.subjectService.getAllSubjects().subscribe({
      next: data => {
        this.subjects = data
      },
      error: err => {
        console.log(err)
        this.authService.logOut()
      }
    })
  }

  getStudents() {
    this.studentService.getStudents().subscribe({
      next: data => {
        this.students = data
      },
      error: err => {
        console.log(err)
        if (err.message)
          alert(err.message)
      }
    })
  }

  getTeachers() {
    this.teacherService.getAllTeachers().subscribe({
      next: data => {
        this.teachers = data
      },
      error: err => {
        console.log(err)
        if (err.message)
          alert(err.message)
      }
    })
  }

  registerStudentFunc(data: any) {
    data.role = "ROLE_STUDENT"
    return this.authService.registerStudent(data)
  }

  updateStudentFunc(data: any) {
    return this.studentService.updateStudent(data.id, data)
  }

  deleteStudent(id: number) {
    this.studentService.deleteStudent(id).subscribe({
      next: data => {
        console.log(data)
        this.students = this.students.filter(s => s.id != id)
      },
      error: err => {
        console.log(err)
        alert("Error occurred during operation")
      }
    })
  }

  registerTeacherFunc(data: any) {
    data.role = "ROLE_TEACHER"
    return this.authService.registerTeacher(data)
  }

  deleteTeacher(id: number) {
    this.teacherService.deleteTeacher(id).subscribe({
      next: data => {
        console.log(data)
        this.students = this.students.filter(s => s.id != id)
      },
      error: err => {
        console.log(err)
        alert("Error occurred during operation")
      }
    })
  }

  updateTeacherFunc(data: any) {
    return this.teacherService.updateTeacher(data.id, data)
  }
}

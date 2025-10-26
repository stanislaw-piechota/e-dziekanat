import {Component, inject, OnInit, ViewChild} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {AuthService} from '../services/auth.service';
import {SubjectService} from '../services/subject.service';
import Subject from '../types/subject';
import {Location, NgIf} from '@angular/common';
import {ProfileInfo, ProfileInfoComponent} from '../profile-info/profile-info.component';
import {Tab, TabList, TabPanel, TabPanels, Tabs} from 'primeng/tabs';
import {StudentCardComponent} from './student-card/student-card.component';
import {Accordion} from 'primeng/accordion';
import {UserSearchComponent} from './user-search/user-search.component';
import {StorageService} from '../services/storage.service';
import {FilterComponent} from '../filter/filter.component';
import Student from '../types/student';
import {TableModule} from 'primeng/table';
import Teacher from '../types/teacher';
import {StudentService} from '../services/student.service';
import {map} from 'rxjs';
import {TeacherService} from '../services/teacher.service';
import {TeacherRemoveButtonComponent} from './teacher-remove-button/teacher-remove-button.component';

const studentLayout = [
  {name: "ID", attr: "id"},
  {name: "First name", attr: "firstName"},
  {name: "Last name", attr: "lastName"},
  {name: "Email", attr: "email"},
  {name: "Major", attr: "major"},
  {name: "Semester", attr: "semester"}
]

const teacherLayout = [
  {name: "ID", attr: "id"},
  {name: "First name", attr: "firstName"},
  {name: "Last name", attr: "lastName"},
  {name: "Email", attr: "email"},
  {name: "Title", attr: "title"}
]

@Component({
  selector: 'app-subject',
  imports: [
    ProfileInfoComponent,
    NgIf,
    Tabs,
    TabList,
    Tab,
    TabPanels,
    TabPanel,
    StudentCardComponent,
    Accordion,
    UserSearchComponent,
    FilterComponent,
    TableModule,
    TeacherRemoveButtonComponent
  ],
  templateUrl: './subject.component.html',
  styleUrl: './subject.component.css'
})
export class SubjectComponent implements OnInit{
  @ViewChild('studentFilter') studentFilter!: FilterComponent<Student>
  @ViewChild('teacherFilter') teacherFilter!: FilterComponent<Teacher>

  id!: number;
  subject?: Subject
  subjectDetails: ProfileInfo[] = []
  availableStudents!: Student[]
  availableTeachers!: Teacher[]
  private route = inject(ActivatedRoute)
  private authService = inject(AuthService)
  private subjectService = inject(SubjectService)
  private studentService = inject(StudentService)
  private teacherService = inject(TeacherService)
  private storageService = inject(StorageService)
  private location = inject(Location)

  tabIndex = this.storageService.getTabIndex()
  studentTabIndex = this.storageService.getStudentTabIndex()
  isAdmin = this.authService.isAdmin()

  logOut = () => this.authService.logOut()

  ngOnInit() {
    this.id = parseInt(this.route.snapshot.paramMap.get("id")!)
    this.getSubject()
  }

  onTabChange(index: any) {
    this.storageService.saveTabIndex(index)
    this.tabIndex = index
  }

  onStudentTabChange(index: any) {
    this.storageService.saveStudentTabIndex(index)
    this.studentTabIndex = index
  }

  getSubject() {
    this.subjectService.getSubject(this.id).subscribe({
      next: data => {
        this.subject = data
        this.subjectDetails = [
          {name: "ID", value: this.subject.id},
          {name: "Name", value: this.subject.name}
        ]
        this.getStudents()
        this.getTeachers()
      },
      error: err => {
        console.log(err)
        alert(err.message)
        this.location.back()
      }
    })
  }

  getStudents() {
    this.studentService.getStudents()
      .pipe(
       map(students => students.filter(student =>
         !this.subject?.students?.map(s => s.id).includes(student.id)))
      ).subscribe({
      next: data => {
        this.availableStudents = data
      },
      error: err => {
        console.log(err)
        if (err.message)
          alert(err.message)
      }
    })
  }

  getTeachers() {
    this.teacherService.getAllTeachers()
      .pipe(
        map(teachers => teachers.filter(teacher =>
          !this.subject?.teachers?.map(t => t.id).includes(teacher.id)))
      ).subscribe({
      next: data => {
        this.availableTeachers = data
      },
      error: err => {
        console.log(err)
        if (err.message)
          alert(err.message)
      }
    })
  }

  enrollStudent(studentId: number) {
    this.subjectService.assignStudent(this.subject?.id!, studentId).subscribe({
      next: data => {
        this.subject = data
        this.subjectService.reloadComponent()
      },
      error: err => {
        console.log(err)
        throw new Error(err.error.message)
      }
    })
  }

  enrollTeacher(teacherId: number) {
    this.subjectService.assignTeacher(this.subject?.id!, teacherId).subscribe({
      next: data => {
        this.subject = data
        this.subjectService.reloadComponent()
      },
      error: err => {
        console.log(err)
        throw new Error(err.error.message)
      }
    })
  }

  protected readonly studentLayout = studentLayout;
  protected readonly teacherLayout = teacherLayout;
}

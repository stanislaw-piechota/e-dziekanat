import {Component, inject, OnInit} from '@angular/core';
import Student from '../types/student';
import {StudentService} from '../services/student.service';
import {CardModule} from 'primeng/card';
import {FormsModule} from '@angular/forms';
import {AuthService} from '../services/auth.service';
import {ProfileInfo, ProfileInfoComponent} from '../profile-info/profile-info.component';
import {SubjectDialogComponent} from './subject-dialog/subject-dialog.component';
import {FilterComponent} from '../filter/filter.component';

@Component({
  selector: 'app-student',
  templateUrl: './student.component.html',
  imports: [
    CardModule,
    FormsModule,
    ProfileInfoComponent,
    SubjectDialogComponent,
    FilterComponent
  ],
  styleUrl: './student.component.css'
})
export class StudentComponent implements OnInit {
  student?: Student
  coursesMean?: number[] = []
  profileDetails: ProfileInfo[] = []
  private studentService = inject(StudentService)
  private authService = inject(AuthService)

  logOut = () => this.authService.logOut()

  ngOnInit() {
    this.studentService.getStudent().subscribe({
      next: (data) => {
        this.student = data
        this.coursesMean = new Array(this.student.subjects?.length).fill(0.0)
        this.profileDetails = [
          {name: 'First name', value: this.student?.firstName},
          {name: 'Last name', value: this.student?.lastName},
          {name: 'Email', value: this.student?.email},
          {name: 'Major', value: this.student?.major},
          {name: 'Semester', value: this.student?.semester}
        ]
      },
      error: (err) => {
        this.authService.logOut()
      }
    })
  }
}

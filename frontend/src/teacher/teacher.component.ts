import {Component, inject, OnInit} from '@angular/core';
import {TeacherService} from '../services/teacher.service';
import {AuthService} from '../services/auth.service';
import Teacher from '../types/teacher';
import {ProfileInfo, ProfileInfoComponent} from '../profile-info/profile-info.component';
import {Card} from 'primeng/card';
import {RouterLink} from '@angular/router';
import {StorageService} from '../services/storage.service';
import {FilterComponent} from '../filter/filter.component';

@Component({
  selector: 'app-teacher',
  imports: [
    ProfileInfoComponent,
    Card,
    RouterLink,
    FilterComponent
  ],
  templateUrl: './teacher.component.html',
  styleUrl: './teacher.component.css'
})
export class TeacherComponent implements OnInit {
  teacher?: Teacher;
  profileDetails: ProfileInfo[] = []
  private teacherService = inject(TeacherService)
  private authService = inject(AuthService)
  private storageService = inject(StorageService)

  logOut = () => this.authService.logOut()

  ngOnInit() {
    this.storageService.saveTabIndex(0)
    this.storageService.saveStudentTabIndex(undefined)
    this.teacherService.getTeacher().subscribe({
      next: data => {
        this.teacher = data
        this.profileDetails = [
          {name: 'Title', value: this.teacher?.title},
          {name: 'First name', value: this.teacher?.firstName},
          {name: 'Last name', value: this.teacher?.lastName},
          {name: 'Email', value: this.teacher?.email},
          {name: 'Contact Hours', value: this.teacher?.contactHours}
        ]
      },
      error: err => {
        console.log(err)
        this.authService.logOut()
      }
    })
  }
}

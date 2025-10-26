import {Component, inject, Input} from '@angular/core';
import {Dialog} from 'primeng/dialog';
import {FormsModule} from '@angular/forms';
import {FloatLabel} from 'primeng/floatlabel';
import {InputText} from 'primeng/inputtext';
import {NgIf} from '@angular/common';
import {Button} from 'primeng/button';
import {AuthService} from '../../services/auth.service';
import {Observable, Subscription} from 'rxjs';
import {SubjectService} from '../../services/subject.service';
import {StudentService} from '../../services/student.service';
import {TeacherService} from '../../services/teacher.service';

@Component({
  selector: 'app-register-dialog',
  imports: [
    Dialog,
    FormsModule,
    FloatLabel,
    InputText,
    NgIf,
    Button
  ],
  templateUrl: './register-dialog.component.html',
  styleUrl: './register-dialog.component.css'
})
export class RegisterDialogComponent {
  @Input({required: true}) callback!: (data: any) => Observable<any>
  @Input() isStudentForm = true;
  @Input() updateForm = false;
  data: any = {};
  error: any = {};

  dialogOpen = false
  showDialog = (form?: any) => {
    if (form) {
      this.data = structuredClone(form)
    }
    this.error = {}
    this.dialogOpen = true
  }
  hideDialog = () => {
    this.data = {}
    this.dialogOpen = false
  }

  private subjectService = inject(SubjectService)
  private authService = inject(AuthService)
  private studentService = inject(StudentService)
  private teacherService = inject(TeacherService)

  handleCallback() {
    this.callback(this.data).subscribe({
      next: data => {
        console.log(data)
        this.subjectService.reloadComponent()
        this.hideDialog()
      },
      error: err => {
        console.log(err)
        this.error = err.error
      }
    })
  }
}

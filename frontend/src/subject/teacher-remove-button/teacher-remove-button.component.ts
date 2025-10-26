import {Component, inject, Input} from '@angular/core';
import Teacher from '../../types/teacher';
import {Tooltip} from 'primeng/tooltip';
import {MatIcon} from '@angular/material/icon';
import {Dialog} from 'primeng/dialog';
import Subject from '../../types/subject';
import {SubjectService} from '../../services/subject.service';

@Component({
  selector: 'app-teacher-remove-button',
  imports: [
    MatIcon,
    Tooltip,
    Dialog
  ],
  templateUrl: './teacher-remove-button.component.html',
  styleUrl: './teacher-remove-button.component.css'
})
export class TeacherRemoveButtonComponent {
  @Input({required: true}) teacher?: Teacher
  @Input({required: true}) subject?: Subject

  dialogOpen = false
  showDialog = () => this.dialogOpen = true
  hideDialog = () => this.dialogOpen = false

  private subjectService = inject(SubjectService)

  removeTeacher() {
    this.subjectService.removeTeacher(this.subject?.id!, this.teacher?.id!).subscribe({
      error: err => {
        console.log(err)
        alert("Unexpected error occurred during this operation")
      }
    })
    this.hideDialog()
    this.subjectService.reloadComponent()
  }
}

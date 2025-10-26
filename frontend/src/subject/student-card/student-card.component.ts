import {Component, inject, Input, OnInit} from '@angular/core';
import Student from '../../types/student';
import {AccordionContent, AccordionHeader, AccordionPanel} from 'primeng/accordion';
import {MatIcon} from '@angular/material/icon';
import {Tooltip} from 'primeng/tooltip';
import {Dialog} from 'primeng/dialog';
import {Button} from 'primeng/button';
import {InputText} from 'primeng/inputtext';
import {Select} from 'primeng/select';
import {FormsModule} from '@angular/forms';
import {FloatLabel} from 'primeng/floatlabel';
import {Textarea} from 'primeng/textarea';
import Subject from '../../types/subject';
import {SubjectService} from '../../services/subject.service';
import {NgIf} from '@angular/common';
import {TableModule} from 'primeng/table';
import Grade from '../../types/grade';
import {StorageService} from '../../services/storage.service';
import {AuthService} from '../../services/auth.service';

@Component({
  selector: 'app-student-card',
  imports: [
    AccordionPanel,
    AccordionHeader,
    AccordionContent,
    MatIcon,
    Tooltip,
    Dialog,
    Button,
    InputText,
    Select,
    FormsModule,
    FloatLabel,
    Textarea,
    NgIf,
    TableModule
  ],
  templateUrl: './student-card.component.html',
  styleUrl: './student-card.component.css'
})
export class StudentCardComponent implements OnInit{
  @Input({required: true}) student!: Student
  @Input({required: true}) subject!: Subject
  @Input({required: true}) index!: number

  addGradeDialogOpened = false
  removeStudentDialogOpened = false
  gradeCallback = () => {}
  availableGrades = [
    {label: "2", value: 2},
    {label: "2.5", value: 2.5},
    {label: "3", value: 3},
    {label: "3.5", value: 3.5},
    {label: "4", value: 4},
    {label: "4.5", value: 4.5},
    {label: "5", value: 5}
  ]
  grade: number = 2;
  weight: number = 0;
  assignment!: string;
  comment!: string;
  error?: any;
  grades: Grade[] = [];
  email?: string

  private subjectService = inject(SubjectService)
  private tokenStorageService = inject(StorageService)
  private authService = inject(AuthService)

  isAdmin = this.authService.isAdmin()
  isTeacher = this.authService.isTeacher()

  ngOnInit() {
    this.email = this.tokenStorageService.getEmail()
    this.grades = this.student.grades?.filter(value => value.subject?.id === this.subject.id).reverse()!
  }

  removeStudent() {
    this.subjectService.removeStudent(this.subject.id, this.student.id).subscribe({
      error: err => {
        console.log(err)
        alert("Unexpected error occurred during this operation")
      }
    })
    this.hideRemoveStudentDialog()
    this.subjectService.reloadComponent()
  }

  deleteGrade(gradeId: number) {
    this.subjectService.deleteGrade(gradeId).subscribe({
      next: data => {
        console.log(data)
        this.grades = this.grades.filter(g => g.id !== gradeId)
      },
      error: err => {
        console.log(err)
        if (err.message)
          alert(err.message)
      }
    })
  }

  showRemoveStudentDialog = (event: any) => {
    event.stopPropagation()
    this.removeStudentDialogOpened = true
  }

  hideRemoveStudentDialog = () => this.removeStudentDialogOpened = false

  showGradeDialog = (event: any) => {
    if (event.stopPropagation)
      event.stopPropagation()
    this.addGradeDialogOpened = true;
  }

  showAddGradeDialog(event: any) {
    this.gradeCallback = this.submitGrade
    this.showGradeDialog(event)
  }

  startEditGradeDialog(grade: Grade) {
    this.grade = grade.value
    this.weight = grade.weight
    this.assignment = grade.assignment
    this.comment = grade.comment!
    this.gradeCallback = () => this.editGrade(grade.id)
    this.showGradeDialog({})
  }

  hideGradeDialog = () => {
    this.addGradeDialogOpened = false;
    this.weight = 0
    this.assignment = ''
    this.comment = ''
  }

  submitGrade = () => {
    this.subjectService.addGrade(this.subject, this.student, {
      grade: this.grade,
      weight: this.weight,
      assignment: this.assignment,
      comment: this.comment
    }).subscribe({
      next: (data: any) => {
        const newGrade: Grade = data
        this.grades.push(newGrade)
        this.hideGradeDialog()
      },
      error: err => {
        console.log(err)
        this.error = err.error
        if (err.message)
          alert(err.message)
      }
    })
  }

  editGrade(gradeId: number) {
    this.subjectService.modifyGrade(gradeId, {
      grade: this.grade,
      weight: this.weight,
      assignment: this.assignment,
      comment: this.comment
    }).subscribe({
      next: data => {
        const editedGrade: Grade = data
        this.hideGradeDialog()
        this.grades = this.grades.map(g => g.id === editedGrade.id ? editedGrade : g)
      },
      error: err => {
        console.log(err)
        this.error = err.error
        if (err.message)
          alert(err.message)
      }
    })
  }
}

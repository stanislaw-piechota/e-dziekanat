import {Component, Input, OnInit} from '@angular/core';
import Subject from '../../types/subject';
import {Card} from 'primeng/card';
import {Dialog} from 'primeng/dialog';
import {NgForOf, NgIf} from '@angular/common';
import Grade from '../../types/grade';
import Student from '../../types/student';
import {TableModule} from 'primeng/table';

@Component({
  selector: 'app-subject-dialog',
  imports: [
    Card,
    Dialog,
    NgForOf,
    NgIf,
    TableModule
  ],
  templateUrl: './subject-dialog.component.html',
  styleUrl: './subject-dialog.component.css'
})
export class SubjectDialogComponent implements OnInit {
  @Input({required: true}) subject!: Subject
  @Input({required: true}) student!: Student
  @Input() outerDivClass: string = "w-full"
  grades: Grade[] = []
  dialogVisible = false
  courseMean = "0"

  showDialog = () => this.dialogVisible = true

  calculateMean = () => {
    let sum = 0
    let count = 0
    this.grades.forEach(value => {
      sum += value.value * value.weight
      count += value.weight
    })
    this.courseMean = count !== 0 ? (sum / count).toFixed(2) : "0"
  }

  ngOnInit() {
    this.grades = this.student.grades?.filter(value => value.subject?.id === this.subject.id).reverse()!
    this.calculateMean()
  }
}

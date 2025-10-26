import {Component, inject, Input, ViewChild} from '@angular/core';
import {Tooltip} from 'primeng/tooltip';
import {MatIcon} from '@angular/material/icon';
import {Dialog} from 'primeng/dialog';
import {TableModule} from 'primeng/table';
import Subject from '../../types/subject';
import {NgForOf, NgIf} from '@angular/common';
import {FilterComponent} from '../../filter/filter.component';
import {SubjectService} from '../../services/subject.service';

@Component({
  selector: 'app-user-search',
  imports: [
    MatIcon,
    Tooltip,
    Dialog,
    TableModule,
    NgIf,
    FilterComponent,
    NgForOf,
  ],
  templateUrl: './user-search.component.html',
  styleUrl: './user-search.component.css'
})
export class UserSearchComponent<T> {
  @Input({required: true}) subject?: Subject
  @Input({required: true}) values?: T[]
  @Input({required: true}) layout!: {name: string, attr: string}[]
  @Input({required: true}) callback?: (id: number) => void
  @ViewChild('filterComponent') filterComponent!: FilterComponent<T>

  error?: string;
  assignStudentDialogOpen = false

  // necessary for substitution for this.subjectService in callback()
  private subjectService = inject(SubjectService)

  showAssignStudentDialog = (event: any) => {
    event.stopPropagation()
    this.assignStudentDialogOpen = true
  }
  hideAssignStudentDialog = () => this.assignStudentDialogOpen = false

  handleClick (id: number) {
    try {
      this.callback!(id)
      this.hideAssignStudentDialog()
    } catch (err: any) {
      console.log(err)
      console.log(err.message)
      this.error = err.message
    }
  }
}

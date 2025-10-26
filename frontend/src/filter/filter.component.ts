import {Component, Input, OnChanges, SimpleChanges, TemplateRef} from '@angular/core';
import {AutoComplete} from "primeng/autocomplete";
import {SelectButton} from 'primeng/selectbutton';
import {NgIf, NgTemplateOutlet} from '@angular/common';

@Component({
  selector: 'app-filter',
  imports: [
    AutoComplete,
    SelectButton,
    NgTemplateOutlet,
    NgIf
  ],
  templateUrl: './filter.component.html',
  styleUrl: './filter.component.css'
})
export class FilterComponent<T> implements OnChanges{
  @Input({required: true}) values?: T[];
  @Input() optScheme: string[] = ["$name", " (", "$id", ")"]
  @Input() valueTemplate!: TemplateRef<{$implicit: T, index: number}>
  @Input() showError: boolean = true
  options: string[] = [];
  filteredOptions: string[] = []
  filteredValues?: T[]

  sortingOptions = ["A-Z", "Z-A"]
  ascendingSorting: null | true | false = null

  changeSortingOption = (event: any) => {
    this.ascendingSorting = !event.originalEvent.checked ? null : event.option === "A-Z"
    this.sortObjects()
  }

  sortObjects() {
    if (this.ascendingSorting === null)
      return

    this.filteredValues = this.filteredValues?.sort(
      (v1, v2) => this.buildOption(v1) >= this.buildOption(v2) ? 1 : -1
    )

    if (!this.ascendingSorting)
      this.filteredValues = this.filteredValues?.reverse()
  }

  private filterSubjects(query?: string) {
    if (query === undefined)
      query = ""

    this.filteredOptions = this.options.filter(option =>
      option.toLowerCase().includes(query.toLowerCase()))

    this.filteredValues = this.values?.filter(value =>
      this.filteredOptions.includes(this.buildOption(value)))

    this.sortObjects()
  }

  handleFilterNameChange(event: any) {
    this.filterSubjects(event.target?.value || event.value)
  }

  handleCompleteFilterName(event: {query: string}) {
    this.filterSubjects(event.query)
  }

  buildOption(value: any): string {
    return this.optScheme.map(frag =>
      frag.startsWith("$") ? value[frag.substring(1)] : frag
    ).join("")
  }

  ngOnChanges(changes: SimpleChanges) {
    this.options = this.values?.map(value => this.buildOption(value))!
    this.filteredOptions = this.options
    this.filteredValues = this.values
  }
}

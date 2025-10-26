import {Component, Input} from '@angular/core';
import {NgForOf} from '@angular/common';

export interface ProfileInfo {
  name: string;
  value: string | number;
}

@Component({
  selector: 'app-profile-info',
  imports: [
    NgForOf
  ],
  templateUrl: './profile-info.component.html',
  styleUrl: './profile-info.component.css'
})
export class ProfileInfoComponent {
  @Input({required: true}) details: ProfileInfo[] = []
  @Input({required: false}) header: string = "User details"
}

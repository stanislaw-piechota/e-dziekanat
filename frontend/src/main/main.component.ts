import {Component, inject} from '@angular/core';
import {StorageService} from '../services/storage.service';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-main',
  imports: [
    NgIf
  ],
  templateUrl: './main.component.html',
  styleUrl: './main.component.css'
})
export class MainComponent {
  private tokenStorage = inject(StorageService)
  loggedIn = false
  email: string = ''
  role: string = ''
  redirectPath: string = ''

  ngOnInit() {
    const token = this.tokenStorage.getToken()
    if (token != '{}') {
      this.loggedIn = true
      this.email = this.tokenStorage.getEmail()
      this.role = this.tokenStorage.getRole()
      this.redirectPath = this.role.split("_")[1].toLowerCase()
    }
  }
}

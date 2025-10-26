import {Component, inject} from '@angular/core';
import {AuthService} from '../services/auth.service';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {StorageService} from '../services/storage.service';
import {Router} from '@angular/router';

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  loggedIn = false
  email = ''
  emailError = ''
  password = ''
  passwordError = ''
  error = ''
  private authService = inject(AuthService)
  private tokenStorageService = inject(StorageService)
  private router = inject(Router)

  ngOnInit() {
    const token = this.tokenStorageService.getToken()
    this.loggedIn = token != '{}'
  }

  onSubmit() {
    this.authService.login({email: this.email, password: this.password}).subscribe({
      next: (data) => {
        this.tokenStorageService.saveToken(data.token)
        this.tokenStorageService.saveEmail(data.email)
        this.tokenStorageService.saveRole(data.role)
        const url = data.role.split("_")[1].toLowerCase()
        this.router.navigateByUrl(`/${url}`).then()
      },
      error: (data) => {
        this.passwordError = data.error.password
        this.emailError = data.error.email
        this.error = data.error.message
      }
    })
  }

  signOut() {
    this.tokenStorageService.signOut()
    window.location.reload()
  }
}

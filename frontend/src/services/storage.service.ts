import { Injectable } from '@angular/core';

const TOKEN_KEY = 'AuthToken'
const USERNAME_KEY = 'AuthUsername'
const ROLE_KEY = 'AuthRole'
const TAB_KEY = 'TabIndex'
const STUDENT_TAB_KEY = 'StudentTabIndex'

@Injectable({
  providedIn: 'root'
})
export class StorageService {

  signOut() {
    window.sessionStorage.clear()
  }

  public saveToken(token: string) {
    window.sessionStorage.removeItem(TOKEN_KEY)
    window.sessionStorage.setItem(TOKEN_KEY, token)
  }

  public getToken(): string {
    return sessionStorage.getItem(TOKEN_KEY) || '{}'
  }

  public saveEmail(email: string) {
    window.sessionStorage.removeItem(USERNAME_KEY)
    sessionStorage.setItem(USERNAME_KEY, email)
  }

  public getEmail(): string {
    return sessionStorage.getItem(USERNAME_KEY) || '{}'
  }

  public saveRole(role: string) {
    sessionStorage.removeItem(ROLE_KEY)
    sessionStorage.setItem(ROLE_KEY, role)
  }

  public getRole(): string {
    return sessionStorage.getItem(ROLE_KEY) || '{}'
  }

  public saveTabIndex(index: number) {
    localStorage.setItem(TAB_KEY, index.toString())
  }

  public getTabIndex(): number {
    return parseInt(localStorage.getItem(TAB_KEY) || "0")
  }

  public saveStudentTabIndex(index: number | undefined) {
    localStorage.setItem(STUDENT_TAB_KEY, index?.toString() || "")
  }

  public getStudentTabIndex(): string | number {
    const index = localStorage.getItem(STUDENT_TAB_KEY)
    return index !== null && index !== "" ? parseInt(index) : ""
  }
}

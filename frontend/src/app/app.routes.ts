import { Routes } from '@angular/router';
import {LoginComponent} from '../auth/login.component';
import {MainComponent} from '../main/main.component';
import {StudentComponent} from '../student/student.component';
import {RoleGuard} from '../auth/role.guard';
import {TeacherComponent} from '../teacher/teacher.component';
import {AdminComponent} from '../admin/admin.component';
import {SubjectComponent} from '../subject/subject.component';

export const routes: Routes = [
  {path: "login", component: LoginComponent},
  {path: "student", component: StudentComponent, canActivate: [RoleGuard], data: {role: ["ROLE_STUDENT"]}},
  {path: "teacher", component: TeacherComponent, canActivate: [RoleGuard], data: {role: ["ROLE_TEACHER"]}},
  {path: "subject/:id", component: SubjectComponent, canActivate: [RoleGuard], data: {role: ["ROLE_TEACHER", "ROLE_ADMIN"]}},
  {path: "admin", component: AdminComponent, canActivate: [RoleGuard], data: {role: ["ROLE_ADMIN"]}},
  {path: "", component: MainComponent, pathMatch: "full"}
];

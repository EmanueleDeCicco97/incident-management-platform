import { Routes } from '@angular/router';
import { authGuard, adminGuard, operatorGuard } from './core/guards/auth.guard';
export const routes:Routes=[
 {path:'login',loadComponent:()=>import('./features/auth/login.page').then(m=>m.LoginPage)},
 {path:'',canActivate:[authGuard],loadComponent:()=>import('./layout/shell.component').then(m=>m.ShellComponent),children:[
  {path:'dashboard',loadComponent:()=>import('./features/dashboard/dashboard.page').then(m=>m.DashboardPage)},
  {path:'incidents',loadComponent:()=>import('./features/incidents/incident-list.page').then(m=>m.IncidentListPage)},
  {path:'incidents/new',canActivate:[operatorGuard],loadComponent:()=>import('./features/incidents/incident-create.page').then(m=>m.IncidentCreatePage)},
  {path:'incidents/:id',loadComponent:()=>import('./features/incidents/incident-detail.page').then(m=>m.IncidentDetailPage)},
  {path:'users',canActivate:[adminGuard],loadComponent:()=>import('./features/users/users.page').then(m=>m.UsersPage)},
  {path:'',pathMatch:'full',redirectTo:'dashboard'}
 ]},
 {path:'**',redirectTo:''}
];

import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { User } from '../../shared/models/user.model';
interface LoginResponse { token:string; tokenType:string; expiresInSeconds:number; user:User; }
@Injectable({providedIn:'root'})
export class AuthService {
  private readonly tokenKey='imp_token'; private readonly userKey='imp_user';
  readonly user=signal<User|null>(this.readUser());
  readonly isAuthenticated=computed(()=>!!this.user() && !!this.token());
  constructor(private http:HttpClient, private router:Router){}
  login(usernameOrEmail:string,password:string){return this.http.post<LoginResponse>('/api/auth/login',{usernameOrEmail,password}).pipe(tap(r=>{sessionStorage.setItem(this.tokenKey,r.token);sessionStorage.setItem(this.userKey,JSON.stringify(r.user));this.user.set(r.user);}));}
  logout(){sessionStorage.removeItem(this.tokenKey);sessionStorage.removeItem(this.userKey);this.user.set(null);void this.router.navigate(['/login']);}
  token(){return sessionStorage.getItem(this.tokenKey);}
  hasRole(...roles:string[]){return !!this.user() && roles.includes(this.user()!.role);}
  private readUser():User|null{try{const value=sessionStorage.getItem(this.userKey);return value?JSON.parse(value) as User:null;}catch{return null;}}
}

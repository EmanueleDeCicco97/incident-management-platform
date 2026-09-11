import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { User, UserRole } from '../../shared/models/user.model';

export interface UserWriteRequest {
  username:string;
  email:string;
  firstName:string;
  lastName:string;
  password:string | null;
  role:UserRole;
}

@Injectable({providedIn:'root'})
export class UserApiService {
  constructor(private http:HttpClient){}
  list(){return this.http.get<User[]>('/api/users');}
  create(v:{username:string;email:string;password:string;firstName:string;lastName:string;role:UserRole}){return this.http.post<User>('/api/users',v);}
  update(id:number,v:UserWriteRequest){return this.http.put<User>(`/api/users/${id}`,v);}
  delete(id:number){return this.http.delete<void>(`/api/users/${id}`);}
  role(id:number,role:UserRole){return this.http.patch<User>(`/api/users/${id}/role`,{role});}
  enabled(id:number,enabled:boolean){return this.http.patch<User>(`/api/users/${id}/enabled`,{enabled});}
}

import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Incident, IncidentPage, IncidentPriority, IncidentStatistics, IncidentStatus, Comment, HistoryEntry } from '../../shared/models/incident.model';
@Injectable({providedIn:'root'})
export class IncidentApiService {
 constructor(private http:HttpClient){}
 list(filters:{search?:string;status?:string;priority?:string;slaViolated?:string;page:number;size:number;sort:string}){let p=new HttpParams().set('page',filters.page).set('size',filters.size).set('sort',filters.sort);for(const [k,v] of Object.entries(filters)){if(!['page','size','sort'].includes(k)&&v)p=p.set(k,String(v));}return this.http.get<IncidentPage>('/api/incidents',{params:p});}
 get(id:number){return this.http.get<Incident>(`/api/incidents/${id}`);}
 create(value:{title:string;description:string;priority:IncidentPriority;category:string}){return this.http.post<Incident>('/api/incidents',value);}
 update(id:number,value:{title:string;description:string;category:string}){return this.http.put<Incident>(`/api/incidents/${id}`,value);}
 assign(id:number,userId:number){return this.http.patch<Incident>(`/api/incidents/${id}/assign`,{userId});}
 take(id:number){return this.http.patch<Incident>(`/api/incidents/${id}/take`,{});}
 status(id:number,status:IncidentStatus){return this.http.patch<Incident>(`/api/incidents/${id}/status`,{status});}
 priority(id:number,priority:IncidentPriority){return this.http.patch<Incident>(`/api/incidents/${id}/priority`,{priority});}
 resolve(id:number,resolution:string){return this.http.post<Incident>(`/api/incidents/${id}/resolve`,{resolution});}
 close(id:number){return this.http.post<Incident>(`/api/incidents/${id}/close`,{});}
 reopen(id:number){return this.http.post<Incident>(`/api/incidents/${id}/reopen`,{});}
 comments(id:number){return this.http.get<Comment[]>(`/api/incidents/${id}/comments`);}
 addComment(id:number,content:string){return this.http.post<Comment>(`/api/incidents/${id}/comments`,{content});}
 history(id:number){return this.http.get<HistoryEntry[]>(`/api/incidents/${id}/history`);}
 statistics(){return this.http.get<IncidentStatistics>('/api/incidents/statistics');}
}

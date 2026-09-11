import { DatePipe } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { IncidentApiService } from './incident-api.service';
import { IncidentPage } from '../../shared/models/incident.model';

@Component({
  standalone: true,
  imports: [FormsModule, RouterLink, DatePipe, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  template: `
    <section class="page">
      <div class="heading"><div><h1>Incidents</h1><p>Search, filter and inspect incidents.</p></div><a mat-flat-button routerLink="/incidents/new">Create incident</a></div>
      <div class="filters">
        <mat-form-field appearance="outline"><mat-label>Search</mat-label><input matInput [(ngModel)]="search" (keyup.enter)="load(0)"></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Status</mat-label><mat-select [(ngModel)]="status" (selectionChange)="load(0)"><mat-option value="">All</mat-option>@for(s of statuses;track s){<mat-option [value]="s">{{s}}</mat-option>}</mat-select></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Priority</mat-label><mat-select [(ngModel)]="priority" (selectionChange)="load(0)"><mat-option value="">All</mat-option>@for(p of priorities;track p){<mat-option [value]="p">{{p}}</mat-option>}</mat-select></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>SLA</mat-label><mat-select [(ngModel)]="sla" (selectionChange)="load(0)"><mat-option value="">All</mat-option><mat-option value="true">Violated</mat-option><mat-option value="false">Within SLA</mat-option></mat-select></mat-form-field>
        <button mat-stroked-button (click)="load(0)">Search</button>
      </div>
      @if(error()){<p class="error">{{error()}}</p>}
      <div class="table-wrap"><table><thead><tr><th>ID</th><th>Title</th><th>Priority</th><th>Status</th><th>Assigned</th><th>Created</th><th>SLA</th></tr></thead><tbody>
        @for(i of page()?.content??[];track i.id){<tr><td><a [routerLink]="['/incidents',i.id]">#{{i.id}}</a></td><td><a [routerLink]="['/incidents',i.id]">{{i.title}}</a></td><td><span class="badge">{{i.priority}}</span></td><td>{{i.status}}</td><td>{{i.assignedTo?.username||'—'}}</td><td>{{i.createdAt|date:'dd-MM-yyyy HH:mm:ss'}}</td><td [class.bad]="i.slaViolated">{{i.slaViolated?'VIOLATED':(i.slaDeadline|date:'dd-MM-yyyy HH:mm:ss')}}</td></tr>}
        @empty{<tr><td colspan="7">No incidents found.</td></tr>}
      </tbody></table></div>
      <div class="pager"><button mat-button [disabled]="!page()||page()!.first" (click)="load((page()?.number??0)-1)">Previous</button><span>Page {{(page()?.number??0)+1}} / {{page()?.totalPages||1}} · {{page()?.totalElements||0}} items</span><button mat-button [disabled]="!page()||page()!.last" (click)="load((page()?.number??0)+1)">Next</button></div>
    </section>
  `,
  styles: [`.heading{display:flex;justify-content:space-between;gap:16px}.filters{display:flex;flex-wrap:wrap;gap:12px;align-items:center}.filters mat-form-field{min-width:150px}.filters mat-form-field:first-child{min-width:260px}.table-wrap{overflow:auto;background:white;border:1px solid #eaecf0;border-radius:12px}table{width:100%;border-collapse:collapse;min-width:900px}th,td{text-align:left;padding:13px 14px;border-bottom:1px solid #eaecf0}th{font-size:12px;text-transform:uppercase;color:#667085}td a{color:#175cd3;text-decoration:none}.bad{color:#b42318;font-weight:700}.badge{font-weight:600}.pager{display:flex;justify-content:flex-end;align-items:center;gap:14px;margin-top:14px}`]
})
export class IncidentListPage implements OnInit {
  readonly page = signal<IncidentPage | null>(null);
  readonly error = signal('');
  search = '';
  status = '';
  priority = '';
  sla = '';
  readonly statuses = ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING', 'RESOLVED', 'CLOSED'];
  readonly priorities = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];

  constructor(private readonly api: IncidentApiService) {}

  ngOnInit(): void {
    this.load(0);
  }

  load(pageNumber: number): void {
    this.api.list({search:this.search,status:this.status,priority:this.priority,slaViolated:this.sla,page:pageNumber,size:10,sort:'createdAt,desc'}).subscribe({
      next: page => {
        this.page.set(page);
        this.error.set('');
      },
      error: error => this.error.set(error.message)
    });
  }
}

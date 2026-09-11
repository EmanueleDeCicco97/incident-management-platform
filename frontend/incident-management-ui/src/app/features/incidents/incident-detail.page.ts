import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Observable, finalize } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { UserApiService } from '../users/user-api.service';
import { User } from '../../shared/models/user.model';
import { Comment, HistoryEntry, Incident, IncidentPriority, IncidentStatus } from '../../shared/models/incident.model';
import { IncidentApiService } from './incident-api.service';

@Component({
  standalone: true,
  imports: [DatePipe, FormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  template: `
    <section class="page">
      @if(error()){<p class="error">{{error()}}</p>}
      @if(success()){<p class="success">{{success()}}</p>}

      @if(incident(); as currentIncident){
        <div class="heading">
          <div>
            <h1>#{{currentIncident.id}} · {{currentIncident.title}}</h1>
            <p>{{currentIncident.category}} · created {{currentIncident.createdAt|date:'dd-MM-yyyy HH:mm:ss'}}</p>
          </div>
          <span class="status">{{currentIncident.status}}</span>
        </div>

        <div class="grid">
          <mat-card>
            <mat-card-header><mat-card-title>Incident</mat-card-title></mat-card-header>
            <mat-card-content>
              <p class="description">{{currentIncident.description}}</p>
              <dl>
                <dt>Priority</dt><dd>{{currentIncident.priority}}</dd>
                <dt>Assigned to</dt><dd>{{currentIncident.assignedTo?.username||'Unassigned'}}</dd>
                <dt>SLA deadline</dt><dd>{{currentIncident.slaDeadline|date:'dd-MM-yyyy HH:mm:ss'}}</dd>
                <dt>SLA status</dt><dd [class.bad]="currentIncident.slaViolated">{{currentIncident.slaViolated?'VIOLATED':'Within SLA'}}</dd>
                <dt>Resolution</dt><dd>{{currentIncident.resolution||'—'}}</dd>
              </dl>
            </mat-card-content>
          </mat-card>

          @if(canEdit()){
            <mat-card class="actions-card">
              <mat-card-header><mat-card-title>Actions</mat-card-title></mat-card-header>
              <mat-card-content class="actions">

                <div class="action-section">
                  <h3>Ownership</h3>
                  <div class="button-row">
                    <button type="button" mat-stroked-button
                      [disabled]="busy() || isAssignedToCurrentUser(currentIncident) || isFinal(currentIncident)"
                      (click)="take()">
                      {{isAssignedToCurrentUser(currentIncident) ? 'Assigned to you' : 'Take ownership'}}
                    </button>
                  </div>

                  @if(auth.hasRole('ADMIN')){
                    <div class="action-row">
                      <mat-form-field appearance="outline" subscriptSizing="dynamic">
                        <mat-label>Assign to</mat-label>
                        <mat-select [(ngModel)]="selectedUser" [disabled]="busy() || isFinal(currentIncident)">
                          @for(u of assignable();track u.id){<mat-option [value]="u.id">{{u.username}}</mat-option>}
                        </mat-select>
                      </mat-form-field>
                      <button type="button" mat-stroked-button [disabled]="busy() || !selectedUser || isFinal(currentIncident)" (click)="assign()">Assign</button>
                    </div>
                  }
                </div>

                <div class="action-section">
                  <h3>Workflow</h3>

                  @if(allowedStatuses(currentIncident).length > 0){
                    <div class="action-row">
                      <mat-form-field appearance="outline" subscriptSizing="dynamic">
                        <mat-label>Status</mat-label>
                        <mat-select [(ngModel)]="selectedStatus" [disabled]="busy()">
                          @for(s of allowedStatuses(currentIncident);track s){<mat-option [value]="s">{{s}}</mat-option>}
                        </mat-select>
                      </mat-form-field>
                      <button type="button" mat-stroked-button [disabled]="busy() || !currentIncident.assignedTo" (click)="changeStatus()">Change status</button>
                    </div>
                  } @else if(!isFinal(currentIncident) && !currentIncident.assignedTo) {
                    <p class="hint">Take ownership or assign the incident before changing its workflow status.</p>
                  }

                  <div class="action-row">
                    <mat-form-field appearance="outline" subscriptSizing="dynamic">
                      <mat-label>Priority</mat-label>
                      <mat-select [(ngModel)]="selectedPriority" [disabled]="busy() || isFinal(currentIncident)">
                        @for(p of priorities;track p){<mat-option [value]="p">{{p}}</mat-option>}
                      </mat-select>
                    </mat-form-field>
                    <button type="button" mat-stroked-button [disabled]="busy() || isFinal(currentIncident)" (click)="changePriority()">Change priority</button>
                  </div>
                </div>

                <div class="action-section">
                  <h3>Resolution</h3>
                  @if(!isFinal(currentIncident)){
                    <mat-form-field appearance="outline" class="wide" subscriptSizing="dynamic">
                      <mat-label>Resolution</mat-label>
                      <textarea matInput rows="3" [(ngModel)]="resolution" [disabled]="busy()"></textarea>
                    </mat-form-field>
                  }

                  <div class="button-row lifecycle-buttons">
                    @if(!isFinal(currentIncident)){
                      <button type="button" mat-flat-button [disabled]="busy() || !currentIncident.assignedTo || !resolution.trim()" (click)="resolve()">Resolve</button>
                    }
                    @if(currentIncident.status === 'RESOLVED'){
                      <button type="button" mat-stroked-button [disabled]="busy()" (click)="close()">Close</button>
                    }
                    @if(currentIncident.status === 'RESOLVED' || currentIncident.status === 'CLOSED'){
                      <button type="button" mat-stroked-button [disabled]="busy()" (click)="reopen()">Reopen</button>
                    }
                  </div>
                </div>
              </mat-card-content>
            </mat-card>
          }
        </div>

        <div class="lower">
          <mat-card>
            <mat-card-header><mat-card-title>Comments</mat-card-title></mat-card-header>
            <mat-card-content>
              @for(c of comments();track c.id){
                <div class="entry"><strong>{{c.author.username}}</strong><small>{{c.createdAt|date:'dd-MM-yyyy HH:mm:ss'}}</small><p>{{c.content}}</p></div>
              }
              @if(canEdit()){
                <mat-form-field appearance="outline" class="wide"><mat-label>Add comment</mat-label><textarea matInput [(ngModel)]="comment" [disabled]="busy()"></textarea></mat-form-field>
                <div class="button-row"><button type="button" mat-stroked-button [disabled]="busy() || !comment.trim()" (click)="addComment()">Add comment</button></div>
              }
            </mat-card-content>
          </mat-card>

          <mat-card>
            <mat-card-header><mat-card-title>History</mat-card-title></mat-card-header>
            <mat-card-content>
              @for(h of history();track h.id){
                <div class="entry"><strong>{{h.action}}</strong><small>{{h.timestamp|date:'dd-MM-yyyy HH:mm:ss'}} · {{h.performedBy.username}}</small><p>{{h.oldValue||'—'}} → {{h.newValue||'—'}}</p></div>
              }
            </mat-card-content>
          </mat-card>
        </div>
      }
    </section>
  `,
  styles: [`
    .heading{display:flex;justify-content:space-between;align-items:flex-start;gap:16px;margin-bottom:18px}
    .status{font-weight:700;padding:8px 12px;border-radius:999px;background:#eef4ff;white-space:nowrap}
    .grid,.lower{display:grid;grid-template-columns:1.5fr 1fr;gap:18px;margin-bottom:18px;align-items:start}
    mat-card-content{padding-top:18px}
    .description{white-space:pre-wrap}
    dl{display:grid;grid-template-columns:130px 1fr;gap:8px}
    dt{color:#667085}
    .actions{display:flex;flex-direction:column;gap:20px}
    .action-section{display:flex;flex-direction:column;gap:14px;padding-bottom:18px;border-bottom:1px solid #eaecf0}
    .action-section:last-child{border-bottom:0;padding-bottom:0}
    .action-section h3{margin:0;font-size:15px;color:#344054}
    .action-row{display:grid;grid-template-columns:minmax(0,1fr) auto;align-items:center;gap:16px}
    .action-row mat-form-field{width:100%;margin:0}
    .action-row button{min-width:138px;align-self:center}
    .button-row{display:flex;justify-content:center;align-items:center;gap:12px;flex-wrap:wrap}
    .lifecycle-buttons{margin-top:2px}
    .hint{margin:0;padding:10px 12px;border-radius:8px;background:#f2f4f7;color:#475467;font-size:13px}
    .entry{border-bottom:1px solid #eaecf0;padding:12px 0}
    .entry small{display:block;color:#667085}
    .entry p{margin:6px 0}
    .wide{width:100%;margin-top:4px}
    .bad{color:#b42318;font-weight:700}
    .success{background:#ecfdf3;color:#027a48;padding:10px 12px;border-radius:8px;border:1px solid #abefc6}
    @media(max-width:1100px){.action-row{grid-template-columns:1fr}.action-row button{justify-self:center}}
    @media(max-width:900px){.grid,.lower{grid-template-columns:1fr}.heading{align-items:center}}
  `]
})
export class IncidentDetailPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(IncidentApiService);
  private readonly users = inject(UserApiService);
  readonly auth = inject(AuthService);

  readonly incident = signal<Incident | null>(null);
  readonly comments = signal<Comment[]>([]);
  readonly history = signal<HistoryEntry[]>([]);
  readonly assignable = signal<User[]>([]);
  readonly error = signal('');
  readonly success = signal('');
  readonly busy = signal(false);

  comment = '';
  resolution = '';
  selectedUser?: number;
  selectedStatus: IncidentStatus = 'IN_PROGRESS';
  selectedPriority: IncidentPriority = 'MEDIUM';
  readonly priorities: IncidentPriority[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
  private readonly id = Number(this.route.snapshot.paramMap.get('id'));

  ngOnInit(): void {
    this.reload();
    if (this.auth.hasRole('ADMIN')) {
      this.users.list().subscribe({
        next: users => this.assignable.set(users.filter(user => user.enabled && user.role !== 'VIEWER')),
        error: error => this.error.set(error.message)
      });
    }
  }

  canEdit(): boolean {
    return this.auth.hasRole('ADMIN', 'OPERATOR');
  }

  isFinal(incident: Incident): boolean {
    return incident.status === 'RESOLVED' || incident.status === 'CLOSED';
  }

  isAssignedToCurrentUser(incident: Incident): boolean {
    return !!incident.assignedTo && incident.assignedTo.id === this.auth.user()?.id;
  }

  allowedStatuses(incident: Incident): IncidentStatus[] {
    if (!incident.assignedTo) return [];
    switch (incident.status) {
      case 'ASSIGNED': return ['IN_PROGRESS', 'WAITING'];
      case 'IN_PROGRESS': return ['WAITING'];
      case 'WAITING': return ['IN_PROGRESS'];
      default: return [];
    }
  }

  reload(): void {
    this.api.get(this.id).subscribe({
      next: incident => {
        this.applyIncident(incident);
        this.error.set('');
      },
      error: error => this.error.set(error.message)
    });
    this.reloadTimeline();
  }

  private reloadTimeline(): void {
    this.api.comments(this.id).subscribe({
      next: comments => this.comments.set(comments),
      error: error => this.error.set(error.message)
    });
    this.api.history(this.id).subscribe({
      next: history => this.history.set(history),
      error: error => this.error.set(error.message)
    });
  }

  private applyIncident(incident: Incident): void {
    this.incident.set(incident);
    this.selectedPriority = incident.priority;
    this.resolution = incident.resolution || '';
    const allowed = this.allowedStatuses(incident);
    if (allowed.length > 0 && !allowed.includes(this.selectedStatus)) this.selectedStatus = allowed[0];
  }

  private run(action: Observable<Incident>, message: string): void {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    this.success.set('');
    action.pipe(finalize(() => this.busy.set(false))).subscribe({
      next: incident => {
        this.applyIncident(incident);
        this.success.set(message);
        this.reloadTimeline();
      },
      error: error => this.error.set(error.message)
    });
  }

  take(): void { this.run(this.api.take(this.id), 'Incident assigned to you.'); }
  assign(): void { if (this.selectedUser) this.run(this.api.assign(this.id, this.selectedUser), 'Incident assigned successfully.'); }
  changeStatus(): void { this.run(this.api.status(this.id, this.selectedStatus), 'Status updated.'); }
  changePriority(): void { this.run(this.api.priority(this.id, this.selectedPriority), 'Priority updated.'); }
  resolve(): void { if (this.resolution.trim()) this.run(this.api.resolve(this.id, this.resolution.trim()), 'Incident resolved.'); }
  close(): void { this.run(this.api.close(this.id), 'Incident closed.'); }
  reopen(): void { this.run(this.api.reopen(this.id), 'Incident reopened.'); }
  addComment(): void {
    if (!this.comment.trim() || this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    this.success.set('');
    this.api.addComment(this.id, this.comment.trim()).pipe(finalize(() => this.busy.set(false))).subscribe({
      next: () => {
        this.comment = '';
        this.success.set('Comment added.');
        this.reloadTimeline();
      },
      error: error => this.error.set(error.message)
    });
  }
}

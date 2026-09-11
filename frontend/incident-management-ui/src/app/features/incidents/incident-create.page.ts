import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { IncidentApiService } from './incident-api.service';
import { IncidentPriority } from '../../shared/models/incident.model';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  template: `
    <section class="page narrow">
      <h1>Create incident</h1><p>Opening a new incident automatically calculates its SLA deadline.</p>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <mat-form-field appearance="outline"><mat-label>Title</mat-label><input matInput formControlName="title"></mat-form-field>
        <mat-form-field appearance="outline"><mat-label>Description</mat-label><textarea matInput rows="7" formControlName="description"></textarea></mat-form-field>
        <div class="row"><mat-form-field appearance="outline"><mat-label>Priority</mat-label><mat-select formControlName="priority">@for(p of priorities;track p){<mat-option [value]="p">{{p}}</mat-option>}</mat-select></mat-form-field><mat-form-field appearance="outline"><mat-label>Category</mat-label><input matInput formControlName="category"></mat-form-field></div>
        @if(error()){<p class="error">{{error()}}</p>}
        <button mat-flat-button [disabled]="form.invalid||loading()">Create</button>
      </form>
    </section>
  `,
  styles: [`form{display:flex;flex-direction:column;gap:8px}.narrow{max-width:760px}.row{display:grid;grid-template-columns:1fr 1fr;gap:14px}@media(max-width:600px){.row{grid-template-columns:1fr}}`]
})
export class IncidentCreatePage {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(IncidentApiService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly error = signal('');
  readonly priorities: IncidentPriority[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];

  readonly form = this.fb.nonNullable.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    priority: ['MEDIUM' as IncidentPriority, Validators.required],
    category: ['APPLICATION', Validators.required]
  });

  submit(): void {
    if (this.form.invalid || this.loading()) return;
    this.loading.set(true);
    this.error.set('');
    this.api.create(this.form.getRawValue())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: incident => void this.router.navigate(['/incidents', incident.id]),
        error: error => this.error.set(error.message)
      });
  }
}

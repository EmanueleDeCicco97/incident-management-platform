import { Component, OnInit, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { IncidentApiService } from '../incidents/incident-api.service';
import { IncidentStatistics } from '../../shared/models/incident.model';

@Component({
  standalone: true,
  imports: [MatCardModule],
  template: `
    <section class="page">
      <div class="title"><h1>Dashboard</h1><p>Operational overview of the incident platform.</p></div>
      @if (error()) { <p class="error">{{ error() }}</p> }
      @if (stats(); as currentStats) {
        <div class="grid">
          <mat-card><span>Total</span><strong>{{ currentStats.total }}</strong></mat-card>
          <mat-card><span>Open</span><strong>{{ currentStats.open }}</strong></mat-card>
          <mat-card><span>In progress</span><strong>{{ currentStats.inProgress }}</strong></mat-card>
          <mat-card><span>Resolved</span><strong>{{ currentStats.resolved }}</strong></mat-card>
          <mat-card><span>Closed</span><strong>{{ currentStats.closed }}</strong></mat-card>
          <mat-card><span>Critical</span><strong>{{ currentStats.critical }}</strong></mat-card>
          <mat-card class="danger"><span>SLA violated</span><strong>{{ currentStats.slaViolated }}</strong></mat-card>
        </div>
      }
    </section>
  `,
  styles: [`.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:16px}.grid mat-card{padding:22px}.grid span{color:#667085}.grid strong{font-size:36px;margin-top:8px}.danger strong{color:#b42318}`]
})
export class DashboardPage implements OnInit {
  readonly stats = signal<IncidentStatistics | null>(null);
  readonly error = signal('');

  constructor(private readonly api: IncidentApiService) {}

  ngOnInit(): void {
    this.api.statistics().subscribe({
      next: stats => {
        this.stats.set(stats);
        this.error.set('');
      },
      error: error => this.error.set(error.message)
    });
  }
}

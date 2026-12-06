import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../core/auth/auth.service';
import { ThemeService } from '../core/theme/theme.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatButtonModule],
  template: `
    <mat-toolbar class="topbar">
      <strong>Incident Management</strong>
      <span class="spacer"></span>
      <span class="identity">{{ auth.user()?.username }} · {{ auth.user()?.role }}</span>
      <button mat-button type="button" class="theme-toggle"
        [attr.aria-pressed]="theme.darkMode()"
        (click)="theme.toggle()">
        {{ theme.darkMode() ? '☀ Light mode' : '☾ Dark mode' }}
      </button>
      <button mat-button (click)="auth.logout()">Logout</button>
    </mat-toolbar>

    <div class="layout">
      <aside>
        <a routerLink="/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Dashboard</a>
        <a routerLink="/incidents" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Incidents</a>
        @if (auth.hasRole('ADMIN', 'OPERATOR')) {
          <a routerLink="/incidents/new" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">New incident</a>
        }
        @if (auth.hasRole('ADMIN')) {
          <a routerLink="/users" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Users</a>
        }
      </aside>
      <main><router-outlet /></main>
    </div>
  `,
  styles: [`
    .topbar{position:sticky;top:0;z-index:10}
    .spacer{flex:1}
    .identity{font-size:14px;margin-right:12px}
    .theme-toggle{margin-right:8px}
    .layout{display:grid;grid-template-columns:220px 1fr;min-height:calc(100vh - 64px)}
    aside{background:#101828;padding:20px 12px;display:flex;flex-direction:column;gap:6px;position:sticky;top:64px;height:calc(100vh - 64px);overflow-y:auto;align-self:start}
    aside a{color:#d0d5dd;text-decoration:none;padding:11px 14px;border-radius:8px}
    aside a:hover,aside a.active{background:#344054;color:white}
    main{padding:28px;min-width:0}
    @media(max-width:760px){.layout{grid-template-columns:1fr}aside{position:static;top:auto;height:auto;flex-direction:row;overflow:auto}.identity{display:none}main{padding:18px}}
  `]
})
export class ShellComponent {
  constructor(public auth: AuthService, public theme: ThemeService) {}
}

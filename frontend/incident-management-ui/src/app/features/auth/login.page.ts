import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <div class="login">
      <mat-card>
        <mat-card-header>
          <mat-card-title>Incident Management Platform</mat-card-title>
          <mat-card-subtitle>Sign in to continue</mat-card-subtitle>
        </mat-card-header>

        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="submit()">
            <mat-form-field appearance="outline">
              <mat-label>Username or email</mat-label>
              <input matInput formControlName="usernameOrEmail">
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Password</mat-label>
              <input matInput [type]="showPassword() ? 'text' : 'password'" formControlName="password">
              <button
                mat-icon-button
                matSuffix
                type="button"
                class="password-toggle"
                (click)="showPassword.update(value => !value)"
                [attr.aria-label]="showPassword() ? 'Hide password' : 'Show password'">
                @if (showPassword()) {
                  <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 3l18 18M10.6 10.7a2 2 0 002.7 2.7M9.9 4.2A10.8 10.8 0 0112 4c5.5 0 9.5 5.2 9.5 5.2a13.3 13.3 0 01-3.1 3.5M6.2 6.2A14 14 0 002.5 9.2S6.5 16 12 16c1 0 2-.2 2.9-.5"/></svg>
                } @else {
                  <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2.5 12S6.5 5.2 12 5.2 21.5 12 21.5 12 17.5 18.8 12 18.8 2.5 12 2.5 12z"/><circle cx="12" cy="12" r="3"/></svg>
                }
              </button>
            </mat-form-field>

            @if (error()) {
              <p class="error">{{ error() }}</p>
            }

            <button mat-flat-button type="submit" [disabled]="form.invalid || loading()">
              {{ loading() ? 'Signing in...' : 'Login' }}
            </button>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .login { min-height: 100vh; display: grid; place-items: center; background: #f2f4f7; padding: 20px; }
    mat-card { width: min(420px, 100%); }
    form { display: flex; flex-direction: column; gap: 8px; margin-top: 24px; }
    .error { color: #b42318; }
    .password-toggle svg { width: 22px; height: 22px; fill: none; stroke: currentColor; stroke-width: 1.8; stroke-linecap: round; stroke-linejoin: round; }
  `]
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly error = signal('');
  readonly showPassword = signal(false);

  readonly form = this.fb.nonNullable.group({
    usernameOrEmail: ['', Validators.required],
    password: ['', Validators.required]
  });

  submit(): void {
    if (this.form.invalid || this.loading()) return;

    this.loading.set(true);
    this.error.set('');

    const { usernameOrEmail, password } = this.form.getRawValue();

    this.auth.login(usernameOrEmail, password)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => void this.router.navigate(['/dashboard']),
        error: (err: Error) => this.error.set(err.message || 'Unable to sign in')
      });
  }
}

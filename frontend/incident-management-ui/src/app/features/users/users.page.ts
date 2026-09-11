import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { finalize } from 'rxjs';
import { User, UserRole } from '../../shared/models/user.model';
import { UserApiService } from './user-api.service';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  template: `
    <section class="page">
      <h1>User management</h1>
      <p>ADMIN-only user provisioning, editing, access control and role management.</p>

      <div class="form-card">
        <div class="form-heading">
          <div>
            <h2>{{ editingUserId() ? 'Edit user' : 'Create user' }}</h2>
            @if (editingUserId()) {
              <p>Leave the password empty to keep the current one.</p>
            }
          </div>
          @if (editingUserId()) {
            <button type="button" mat-stroked-button (click)="cancelEdit()">Cancel</button>
          }
        </div>

        <form [formGroup]="form" (ngSubmit)="save()">
          <mat-form-field appearance="outline"><mat-label>Username</mat-label><input matInput formControlName="username"></mat-form-field>
          <mat-form-field appearance="outline"><mat-label>Email</mat-label><input matInput formControlName="email"></mat-form-field>
          <mat-form-field appearance="outline"><mat-label>First name</mat-label><input matInput formControlName="firstName"></mat-form-field>
          <mat-form-field appearance="outline"><mat-label>Last name</mat-label><input matInput formControlName="lastName"></mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>{{ editingUserId() ? 'New password (optional)' : 'Password' }}</mat-label>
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
          <mat-form-field appearance="outline">
            <mat-label>Role</mat-label>
            <mat-select formControlName="role">
              @for (r of roles; track r) { <mat-option [value]="r">{{ r }}</mat-option> }
            </mat-select>
          </mat-form-field>
          <button type="submit" mat-flat-button [disabled]="form.invalid || saving()">
            {{ saving() ? 'Saving...' : (editingUserId() ? 'Save changes' : 'Create user') }}
          </button>
        </form>
      </div>

      @if (message()) { <p class="success">{{ message() }}</p> }
      @if (error()) { <p class="error">{{ error() }}</p> }

      <div class="table-wrap">
        <table>
          <thead><tr><th>User</th><th>Email</th><th>Role</th><th>Enabled</th><th>Actions</th></tr></thead>
          <tbody>
            @for (u of users(); track u.id) {
              <tr>
                <td>{{ u.username }}<br><small>{{ u.firstName }} {{ u.lastName }}</small></td>
                <td>{{ u.email }}</td>
                <td>
                  <mat-form-field class="role-field" appearance="outline" subscriptSizing="dynamic">
                    <mat-select
                      [value]="u.role"
                      [disabled]="isBusy(u.id)"
                      (selectionChange)="setRole(u, $event.value)">
                      @for (r of roles; track r) { <mat-option [value]="r">{{ r }}</mat-option> }
                    </mat-select>
                  </mat-form-field>
                </td>
                <td><span class="status" [class.disabled]="!u.enabled">{{ u.enabled ? 'Yes' : 'No' }}</span></td>
                <td>
                  <div class="actions">
                    <button type="button" mat-stroked-button [disabled]="isBusy(u.id)" (click)="startEdit($event, u)">Edit</button>
                    <button type="button" mat-stroked-button [disabled]="isBusy(u.id)" (click)="toggle($event, u)">{{ u.enabled ? 'Disable' : 'Enable' }}</button>
                    <button type="button" mat-stroked-button class="danger" [disabled]="isBusy(u.id)" (click)="remove($event, u)">Delete</button>
                  </div>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `,
  styles: [`
    .form-card{background:#fff;border:1px solid #eaecf0;border-radius:12px;padding:18px;margin:18px 0}
    .form-heading{display:flex;align-items:flex-start;justify-content:space-between;gap:16px;margin-bottom:12px}.form-heading h2{margin:0 0 4px}.form-heading p{margin:0;color:#667085}
    form{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;align-items:center}form>button{height:48px}
    .table-wrap{overflow:auto;background:white;border:1px solid #eaecf0;border-radius:12px}table{width:100%;border-collapse:collapse}th,td{text-align:left;padding:13px;border-bottom:1px solid #eaecf0;vertical-align:middle}small{color:#667085}.role-field{width:170px;margin:0}
    .actions{display:flex;gap:8px;align-items:center;flex-wrap:wrap}.danger{color:#b42318;border-color:#fecdca}.status{font-weight:600;color:#027a48}.status.disabled{color:#b42318}.error{color:#b42318}.success{color:#027a48}
    .password-toggle svg{width:22px;height:22px;fill:none;stroke:currentColor;stroke-width:1.8;stroke-linecap:round;stroke-linejoin:round}
    @media(max-width:900px){form{grid-template-columns:1fr}.actions{min-width:250px}}
  `]
})
export class UsersPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(UserApiService);

  readonly users = signal<User[]>([]);
  readonly error = signal('');
  readonly message = signal('');
  readonly busyUserIds = signal<Set<number>>(new Set());
  readonly editingUserId = signal<number | null>(null);
  readonly showPassword = signal(false);
  readonly saving = signal(false);
  readonly roles: UserRole[] = ['ADMIN', 'OPERATOR', 'VIEWER'];

  readonly form = this.fb.nonNullable.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    password: ['', [Validators.required, Validators.minLength(8)]],
    role: ['VIEWER' as UserRole, Validators.required]
  });

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.list().subscribe({
      next: users => { this.users.set(users); this.error.set(''); },
      error: error => this.error.set(error.message)
    });
  }

  save(): void {
    if (this.form.invalid || this.saving()) return;
    const value = this.form.getRawValue();
    const id = this.editingUserId();
    this.saving.set(true);
    this.error.set('');
    this.message.set('');

    const request$ = id
      ? this.api.update(id, { ...value, password: value.password || null })
      : this.api.create(value);

    request$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: user => {
        if (id) {
          this.replaceUser(user);
          this.message.set(`User ${user.username} updated.`);
        } else {
          this.users.update(users => [...users, user]);
          this.message.set(`User ${user.username} created.`);
        }
        this.resetForm();
      },
      error: error => this.error.set(error.message)
    });
  }

  startEdit(event: Event, user: User): void {
    event.preventDefault();
    event.stopPropagation();
    this.editingUserId.set(user.id);
    this.showPassword.set(false);
    this.form.controls.password.setValidators([Validators.minLength(8)]);
    this.form.controls.password.updateValueAndValidity();
    this.form.reset({ username: user.username, email: user.email, firstName: user.firstName, lastName: user.lastName, password: '', role: user.role });
    this.error.set('');
    this.message.set('');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cancelEdit(): void { this.resetForm(); }

  setRole(user: User, role: UserRole): void {
    if (role === user.role || this.isBusy(user.id)) return;
    this.setBusy(user.id, true);
    this.api.role(user.id, role).pipe(finalize(() => this.setBusy(user.id, false))).subscribe({
      next: updated => { this.replaceUser(updated); this.error.set(''); this.message.set(`Role updated for ${updated.username}.`); },
      error: error => { this.users.update(users => [...users]); this.error.set(error.message); }
    });
  }

  toggle(event: Event, user: User): void {
    event.preventDefault();
    event.stopPropagation();
    if (this.isBusy(user.id)) return;
    this.setBusy(user.id, true);
    this.error.set('');
    this.message.set('');
    this.api.enabled(user.id, !user.enabled).pipe(finalize(() => this.setBusy(user.id, false))).subscribe({
      next: updated => { this.replaceUser(updated); this.message.set(`${updated.username} ${updated.enabled ? 'enabled' : 'disabled'}.`); },
      error: error => this.error.set(error.message)
    });
  }

  remove(event: Event, user: User): void {
    event.preventDefault();
    event.stopPropagation();
    if (this.isBusy(user.id)) return;
    if (!window.confirm(`Delete user ${user.username}? This action cannot be undone.`)) return;
    this.setBusy(user.id, true);
    this.error.set('');
    this.message.set('');
    this.api.delete(user.id).pipe(finalize(() => this.setBusy(user.id, false))).subscribe({
      next: () => {
        this.users.update(users => users.filter(item => item.id !== user.id));
        if (this.editingUserId() === user.id) this.resetForm();
        this.message.set(`User ${user.username} deleted.`);
      },
      error: error => this.error.set(error.message)
    });
  }

  isBusy(userId: number): boolean { return this.busyUserIds().has(userId); }

  private resetForm(): void {
    this.editingUserId.set(null);
    this.showPassword.set(false);
    this.form.controls.password.setValidators([Validators.required, Validators.minLength(8)]);
    this.form.reset({ username: '', email: '', firstName: '', lastName: '', password: '', role: 'VIEWER' });
    this.form.controls.password.updateValueAndValidity();
  }

  private replaceUser(updated: User): void {
    this.users.update(users => users.map(user => user.id === updated.id ? updated : user));
  }

  private setBusy(userId: number, busy: boolean): void {
    this.busyUserIds.update(current => {
      const next = new Set(current);
      busy ? next.add(userId) : next.delete(userId);
      return next;
    });
  }
}

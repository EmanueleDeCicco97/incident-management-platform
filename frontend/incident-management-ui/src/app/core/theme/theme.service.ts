import { DOCUMENT } from '@angular/common';
import { Injectable, signal, inject } from '@angular/core';

const THEME_STORAGE_KEY = 'incident-management-theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);
  readonly darkMode = signal(this.readPreference());

  constructor() {
    this.applyTheme(this.darkMode());
  }

  toggle(): void {
    const darkMode = !this.darkMode();
    this.darkMode.set(darkMode);
    this.document.defaultView?.localStorage.setItem(THEME_STORAGE_KEY, darkMode ? 'dark' : 'light');
    this.applyTheme(darkMode);
  }

  private readPreference(): boolean {
    return this.document.defaultView?.localStorage.getItem(THEME_STORAGE_KEY) !== 'light';
  }

  private applyTheme(darkMode: boolean): void {
    this.document.documentElement.classList.toggle('dark-theme', darkMode);
  }
}

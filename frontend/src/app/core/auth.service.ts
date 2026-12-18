import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AdminProfile, LoginResponse } from './models';

const TOKEN_KEY = 'uq.token';
const PROFILE_KEY = 'uq.admin';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly profileSignal = signal<AdminProfile | null>(this.readStoredProfile());
  readonly profile = this.profileSignal.asReadonly();
  readonly isAuthenticated = computed(() => this.profileSignal() !== null && this.token !== null);

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiBaseUrl}/auth/login`, { username, password })
      .pipe(
        tap((response) => {
          localStorage.setItem(TOKEN_KEY, response.token);
          localStorage.setItem(PROFILE_KEY, JSON.stringify(response.admin));
          this.profileSignal.set(response.admin);
        })
      );
  }

  logout(): void {
    this.clear();
    this.router.navigate(['/login']);
  }

  /** Called by the interceptor when the API answers 401. */
  forceLogout(): void {
    this.clear();
    this.router.navigate(['/login']);
  }

  private clear(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(PROFILE_KEY);
    this.profileSignal.set(null);
  }

  private readStoredProfile(): AdminProfile | null {
    const raw = localStorage.getItem(PROFILE_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as AdminProfile;
    } catch {
      return null;
    }
  }
}

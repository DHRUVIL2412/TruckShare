import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface UserState {
  email: string;
  role: string;
  verificationStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
}

export interface AuthResponse {
  token: string;
  email: string;
  role: string;
  verificationStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/auth`;
  
  // Signals for managing state
  readonly currentUser = signal<UserState | null>(null);
  readonly isAuthenticated = computed(() => this.currentUser() !== null);

  constructor(private http: HttpClient, private router: Router) {
    this.restoreSession();
  }

  register(userData: any): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, userData).pipe(
      tap(res => this.handleAuthSuccess(res))
    );
  }

  login(credentials: any): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap(res => this.handleAuthSuccess(res))
    );
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  getUserRole(): string | null {
    const user = this.currentUser();
    return user ? user.role : null;
  }

  getUserVerificationStatus(): string | null {
    const user = this.currentUser();
    return user ? user.verificationStatus : null;
  }

  private handleAuthSuccess(res: AuthResponse): void {
    localStorage.setItem('token', res.token);
    const userState: UserState = {
      email: res.email,
      role: res.role,
      verificationStatus: res.verificationStatus
    };
    localStorage.setItem('user', JSON.stringify(userState));
    this.currentUser.set(userState);
  }

  private restoreSession(): void {
    const token = localStorage.getItem('token');
    const userJson = localStorage.getItem('user');
    if (token && userJson) {
      try {
        const userState: UserState = JSON.parse(userJson);
        this.currentUser.set(userState);
      } catch (e) {
        this.logout();
      }
    }
  }
}

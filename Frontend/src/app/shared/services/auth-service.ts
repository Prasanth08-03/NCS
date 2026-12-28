import { Injectable, resolveForwardRef } from '@angular/core';
import { environment } from '../../../environments/environment.development';
import { HttpClient } from '@angular/common/http';
import { AbstractControl, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { BehaviorSubject, tap } from 'rxjs';
import { Token } from '@angular/compiler';
import { Router } from '@angular/router';
import { ChangePassword } from '../components/change-password/change-password';


@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private apiUrl = environment.apiUrl + '/auth';

  private currenUserSubject = new BehaviorSubject<any>(null);
  private currentUser$ = this.currenUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router) { }


  passwordMatchValidator(passwordControlName: string): ValidatorFn {
    return (confirmControl: AbstractControl): ValidationErrors | null => {
      if (!confirmControl.parent) return null;
      const password = confirmControl.parent.get(passwordControlName)?.value;
      const confirmPassword = confirmControl.value;
      return password === confirmPassword ? null : { passwordMisMatch: true }

    }
  }

  signup(signupData: any) {
    return this.http.post(this.apiUrl + '/signUp', signupData);
  }

  verifyEmail(token: string) {
    return this.http.get(this.apiUrl + '/verify-email?token=' + token

    );
  }
  login(loginData: any) {
    return this.http.post(this.apiUrl + '/login', loginData)
      .pipe(
        tap(response => this.handleAuthSuccess(response))
      );
  }
  handleAuthSuccess(authData: any) {
    if (authData?.token) {
      localStorage.setItem('token', authData.token);
    }
    this.setCuurentUser(authData);
  }

  setCuurentUser(user: any | null) {
    this.currenUserSubject.next(user);
  }

  getCurrentUser() {
    return this.currenUserSubject.value;
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  redirectBasedOnRole() {
    const targetUrl = this.isAdmin() ? '/admin' : '/home';
    this.router.navigate([targetUrl]);
  }

  isAdmin(): boolean {
    const user = this.getCurrentUser();
    return user?.role === 'ADMIN';
  }

  resendVerificationEmail(email: string) {
    return this.http.post(this.apiUrl + '/resend-verification', { email });
  }
  forgotPassword(email: string) {
    return this.http.post(this.apiUrl + '/forgot-Password', { email });
  }
  resetPassword(token: string, newPassword: string) {
    return this.http.post(this.apiUrl + '/reset-Password', { token, newPassword });
  }
  initializeAuth(): Promise<void> {
    return new Promise((resolve) => {
      if (!this.isLoggedIn()) {
        this.handleAuthSuccess(null);
        resolve();
        return;
      }
      this.fetchCurrentUser().subscribe({
        next: (user) => {
          this.handleAuthSuccess(user);
          resolve();
        },
        error: () => {
          this.handleAuthSuccess(null);
          resolve();
        }
      })
    })
  }
  private fetchCurrentUser() {
    return this.http.get(this.apiUrl + '/current-user')
  }
  logout() {
    localStorage.removeItem('token');
    this.currenUserSubject.next(null);
    this.router.navigate(['/']);
  }
  changePassword(changePasswordData: any) {
    return this.http.post(this.apiUrl + '/change-Password', changePasswordData);
  }
}


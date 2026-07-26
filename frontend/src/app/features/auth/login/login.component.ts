import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email = '';
  password = '';
  errorMessage = signal<string | null>(null);
  isLoading = signal(false);

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit(): void {
    if (!this.email || !this.password) {
      this.errorMessage.set('Please fill in all fields.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.authService.login({ email: this.email, password: this.password }).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        this.redirectUser(res);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.status === 401 ? 'Invalid email or password.' : 'An error occurred. Please try again.');
      }
    });
  }

  private redirectUser(res: any): void {
    if (res.role === 'ADMIN') {
      this.router.navigate(['/admin']);
    } else if (res.role === 'TRANSPORTER') {
      if (res.verificationStatus === 'APPROVED') {
        this.router.navigate(['/transporter']);
      } else {
        this.router.navigate(['/pending-verification']);
      }
    } else if (res.role === 'CUSTOMER') {
      this.router.navigate(['/customer']);
    }
  }
}

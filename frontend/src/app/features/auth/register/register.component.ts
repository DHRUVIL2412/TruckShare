import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  email = '';
  password = '';
  role: 'CUSTOMER' | 'TRANSPORTER' = 'CUSTOMER';
  
  // Transporter specific fields
  licenseNumber = '';
  verificationDocUrl = '';

  errorMessage = signal<string | null>(null);
  isLoading = signal(false);

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit(): void {
    if (!this.email || !this.password || !this.role) {
      this.errorMessage.set('Please fill in all basic fields.');
      return;
    }

    if (this.role === 'TRANSPORTER' && (!this.licenseNumber || !this.verificationDocUrl)) {
      this.errorMessage.set('Please fill in license number and verification document URL.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);

    const payload: any = {
      email: this.email,
      password: this.password,
      role: this.role
    };

    if (this.role === 'TRANSPORTER') {
      payload.licenseNumber = this.licenseNumber;
      payload.verificationDocUrl = this.verificationDocUrl;
    }

    this.authService.register(payload).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res.role === 'TRANSPORTER') {
          this.router.navigate(['/pending-verification']);
        } else {
          this.router.navigate(['/customer']);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.status === 400 ? 'Email is already in use.' : 'Registration failed. Please try again.');
      }
    });
  }
}

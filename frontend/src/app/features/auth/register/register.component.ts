import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { DocumentService } from '../../../core/services/document.service';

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
  verificationFile: File | null = null;
  verificationDocUrl = '';

  errorMessage = signal<string | null>(null);
  isLoading = signal(false);

  constructor(
    private authService: AuthService,
    private documentService: DocumentService,
    private router: Router
  ) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;

    if (!file) {
      this.verificationFile = null;
      this.errorMessage.set('Please choose a PDF document for verification.');
      return;
    }

    if (file.type !== 'application/pdf') {
      this.verificationFile = null;
      this.errorMessage.set('Only PDF files are allowed for verification.');
      return;
    }

    this.verificationFile = file;
    this.errorMessage.set(null);
  }

  onSubmit(): void {
    if (!this.email || !this.password || !this.role) {
      this.errorMessage.set('Please fill in all basic fields.');
      return;
    }

    if (this.role === 'TRANSPORTER' && (!this.licenseNumber || !this.verificationFile)) {
      this.errorMessage.set('Please fill in the license number and upload a PDF verification document.');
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
    }

    const register = () => {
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
    };

    if (this.role === 'TRANSPORTER' && this.verificationFile) {
      this.documentService.uploadPdf(this.verificationFile).subscribe({
        next: (docUrl) => {
          payload.verificationDocUrl = docUrl;
          register();
        },
        error: () => {
          this.isLoading.set(false);
          this.errorMessage.set('Document upload failed. Please try a different PDF file.');
        }
      });
      return;
    }

    register();
  }
}

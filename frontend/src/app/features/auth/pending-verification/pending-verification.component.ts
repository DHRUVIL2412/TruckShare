import { Component, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-pending-verification',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './pending-verification.component.html',
  styleUrls: ['./pending-verification.component.css']
})
export class PendingVerificationComponent {
  
  status = computed(() => {
    const user = this.authService.currentUser();
    return user ? user.verificationStatus : 'PENDING';
  });

  constructor(private authService: AuthService, private router: Router) {}

  onLogout(): void {
    this.authService.logout();
  }

  onRefresh(): void {
    // Attempt to log in again using saved details or just recheck
    const user = this.authService.currentUser();
    if (user) {
      this.authService.login({ email: user.email, password: 'password' }).subscribe({
        next: (res) => {
          if (res.verificationStatus === 'APPROVED') {
            this.router.navigate(['/transporter']);
          }
        },
        error: () => {
          // If login fails (due to password change or mock password), logout
          this.authService.logout();
        }
      });
    }
  }
}

import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};

export const roleGuard = (allowedRoles: string[]): CanActivateFn => {
  return (route, state) => {
    const authService = inject(AuthService);
    const router = inject(Router);

    if (!authService.isAuthenticated()) {
      router.navigate(['/login']);
      return false;
    }

    const userRole = authService.getUserRole();
    if (userRole && allowedRoles.includes(userRole)) {
      return true;
    }

    // Redirect to their respective dashboard if they don't match this role
    if (userRole === 'ADMIN') {
      router.navigate(['/admin']);
    } else if (userRole === 'TRANSPORTER') {
      router.navigate(['/transporter']);
    } else if (userRole === 'CUSTOMER') {
      router.navigate(['/customer']);
    } else {
      router.navigate(['/login']);
    }
    return false;
  };
};

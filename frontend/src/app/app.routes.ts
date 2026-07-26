import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { PendingVerificationComponent } from './features/auth/pending-verification/pending-verification.component';
import { AdminComponent } from './features/admin/admin.component';
import { TransporterComponent } from './features/transporter/transporter.component';
import { CustomerComponent } from './features/customer/customer.component';
import { authGuard, roleGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { 
    path: 'pending-verification', 
    component: PendingVerificationComponent, 
    canActivate: [authGuard] 
  },
  { 
    path: 'admin', 
    component: AdminComponent, 
    canActivate: [authGuard, roleGuard(['ADMIN'])] 
  },
  { 
    path: 'transporter', 
    component: TransporterComponent, 
    canActivate: [authGuard, roleGuard(['TRANSPORTER'])] 
  },
  { 
    path: 'customer', 
    component: CustomerComponent, 
    canActivate: [authGuard, roleGuard(['CUSTOMER'])] 
  },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];

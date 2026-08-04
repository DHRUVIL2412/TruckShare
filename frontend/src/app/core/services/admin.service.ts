import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { TruckDto, RouteDto, BookingDto, TrackingUpdateDto } from './transporter.service';

export interface TransporterDocDto {
  userId: number;
  email: string;
  licenseNumber: string;
  verificationDocUrl: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
}

export interface User {
  id: number;
  email: string;
  role: 'ADMIN' | 'TRANSPORTER' | 'CUSTOMER';
  verificationStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
}

export interface Truck {
  id: number;
  registrationNumber: string;
  vehicleType: string;
  totalCapacityKg: number;
}

export interface TripDetailsDto {
  route: RouteDto;
  truck: TruckDto;
  bookings: BookingDto[];
  trackingUpdates: TrackingUpdateDto[];
  transporterEmail?: string;
  transporterId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/admin`;

  constructor(private http: HttpClient) {}

  getTransporters(): Observable<TransporterDocDto[]> {
    return this.http.get<TransporterDocDto[]>(`${this.apiUrl}/transporters`);
  }

  verifyTransporter(userId: number, status: 'APPROVED' | 'REJECTED'): Observable<string> {
    return this.http.put(`${this.apiUrl}/transporters/${userId}/verify`, null, {
      params: { status },
      responseType: 'text'
    });
  }

  // --- USER MANAGEMENT ---
  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/users`);
  }

  updateUser(userId: number, user: User): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/users/${userId}`, user);
  }

  resetPassword(userId: number, password: string): Observable<string> {
    return this.http.put(`${this.apiUrl}/users/${userId}/reset-password`, null, {
      params: { password },
      responseType: 'text'
    });
  }

  // --- FLEET MANAGEMENT ---
  getTrucks(): Observable<Truck[]> {
    return this.http.get<Truck[]>(`${this.apiUrl}/trucks`);
  }

  updateTruck(truckId: number, truck: Truck): Observable<Truck> {
    return this.http.put<Truck>(`${this.apiUrl}/trucks/${truckId}`, truck);
  }

  deleteTruck(truckId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/trucks/${truckId}`);
  }

  // --- TRIP MONITORING ---
  getTrips(): Observable<TripDetailsDto[]> {
    return this.http.get<TripDetailsDto[]>(`${this.apiUrl}/trips`);
  }
}

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface TruckDto {
  id?: number;
  registrationNumber: string;
  vehicleType: string;
  totalCapacityKg: number;
}

export interface RouteStopDto {
  location: string;
  distanceFromPreviousKm: number;
}

export interface RouteDto {
  id?: number;
  truckId: number;
  truckRegistrationNumber?: string;
  source: string;
  destination: string;
  departureDate: string; // ISO Date YYYY-MM-DD
  totalCapacityKg?: number;
  availableCapacityKg?: number;
  ratePerKm?: number;
  stops?: RouteStopDto[];
  distanceKm?: number;
}

export interface BookingDto {
  id: number;
  customerId: number;
  customerEmail: string;
  routeId: number;
  bookedCapacityKg: number;
  status: 'REQUESTED' | 'ACCEPTED' | 'IN_TRANSIT' | 'REACHED_STOP' | 'COMPLETED' | 'REJECTED' | 'CANCELLED';
  totalCost: number;
  source: string;
  destination: string;
  departureDate: string;
  cargoType?: 'DRY_VAN' | 'LIQUID' | 'FUEL' | 'REFRIGERATED';
  rejectionReason?: string;
}

export interface TrackingUpdateDto {
  id?: number;
  bookingId: number;
  currentLocation: string;
  statusMessage: string;
  timestamp?: string;
}

@Injectable({
  providedIn: 'root'
})
export class TransporterService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/transporter`;

  constructor(private http: HttpClient) {}

  addTruck(truck: TruckDto): Observable<TruckDto> {
    return this.http.post<TruckDto>(`${this.apiUrl}/trucks`, truck);
  }

  getTrucks(): Observable<TruckDto[]> {
    return this.http.get<TruckDto[]>(`${this.apiUrl}/trucks`);
  }

  publishRoute(route: RouteDto): Observable<RouteDto> {
    return this.http.post<RouteDto>(`${this.apiUrl}/routes`, route);
  }

  getRoutes(): Observable<RouteDto[]> {
    return this.http.get<RouteDto[]>(`${this.apiUrl}/routes`);
  }

  getIncomingBookings(): Observable<BookingDto[]> {
    return this.http.get<BookingDto[]>(`${this.apiUrl}/bookings`);
  }

  updateBookingStatus(bookingId: number, status: 'ACCEPTED' | 'REJECTED' | 'CANCELLED' | 'COMPLETED', reason?: string): Observable<string> {
    const params: any = { status };
    if (reason) {
      params.reason = reason;
    }
    return this.http.put(`${this.apiUrl}/bookings/${bookingId}/status`, null, {
      params,
      responseType: 'text'
    });
  }

  addTrackingUpdate(tracking: TrackingUpdateDto): Observable<TrackingUpdateDto> {
    return this.http.post<TrackingUpdateDto>(`${this.apiUrl}/tracking`, tracking);
  }
}

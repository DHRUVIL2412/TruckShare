import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RouteDto, BookingDto, TrackingUpdateDto } from './transporter.service';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/customer`;

  constructor(private http: HttpClient) {}

  searchRoutes(source: string, destination: string, capacity: number, cargoType?: string): Observable<RouteDto[]> {
    const params: any = { source, destination, capacity: capacity.toString() };
    if (cargoType) {
      params.cargoType = cargoType;
    }
    return this.http.get<RouteDto[]>(`${this.apiUrl}/routes/search`, { params });
  }

  bookCargoSpace(routeId: number, bookedCapacityKg: number, cargoType?: string, source?: string, destination?: string): Observable<BookingDto> {
    return this.http.post<BookingDto>(`${this.apiUrl}/bookings`, {
      routeId,
      bookedCapacityKg,
      cargoType,
      source,
      destination
    });
  }

  getBookings(): Observable<BookingDto[]> {
    return this.http.get<BookingDto[]>(`${this.apiUrl}/bookings`);
  }

  getTrackingUpdates(bookingId: number): Observable<TrackingUpdateDto[]> {
    return this.http.get<TrackingUpdateDto[]>(`${this.apiUrl}/tracking/${bookingId}`);
  }
}

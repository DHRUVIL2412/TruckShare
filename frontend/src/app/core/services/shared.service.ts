import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface TrackingUpdate {
  id: number;
  bookingId: number;
  currentLocation: string;
  statusMessage: string;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class SharedService {
  private trackingApiUrl = `${environment.apiBaseUrl}/api/shared/tracking`;
  private suggestApiUrl = `${environment.apiBaseUrl}/api/shared/locations`;

  constructor(private http: HttpClient) {}

  getTrackingUpdates(bookingId: number): Observable<TrackingUpdate[]> {
    return this.http.get<TrackingUpdate[]>(`${this.trackingApiUrl}/${bookingId}`);
  }

  suggestLocations(query: string): Observable<string[]> {
    return this.http.get<string[]>(`${this.suggestApiUrl}/suggest`, {
      params: { query }
    });
  }
}

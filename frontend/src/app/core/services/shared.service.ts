import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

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
  private trackingApiUrl = 'http://localhost:8080/api/shared/tracking';
  private suggestApiUrl = 'http://localhost:8080/api/shared/locations';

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

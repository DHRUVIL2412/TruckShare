import { Component, OnInit, OnDestroy, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CustomerService } from '../../core/services/customer.service';
import { AuthService } from '../../core/services/auth.service';
import { RouteDto, BookingDto } from '../../core/services/transporter.service';
import { SharedService, TrackingUpdate } from '../../core/services/shared.service';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-customer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './customer.component.html',
  styleUrls: ['./customer.component.css']
})
export class CustomerComponent implements OnInit, OnDestroy {
  // Lists
  searchResults = signal<RouteDto[]>([]);
  myBookings = signal<BookingDto[]>([]);
  trackingHistory = signal<TrackingUpdate[]>([]);

  // Autocomplete suggestions
  sourceSuggestions = signal<string[]>([]);
  destinationSuggestions = signal<string[]>([]);

  // Search parameters
  searchSource = '';
  searchDestination = '';
  searchCapacity = 1000;
  searchCargoType = 'DRY_VAN';

  // Booking overlay state
  selectedRoute = signal<RouteDto | null>(null);
  bookCapacity = 1000;

  // Tracking overlay state
  trackedBookingId = signal<number | null>(null);

  // UI state
  activeTab = signal<'search' | 'bookings'>('search');
  isLoading = signal(false);
  message = signal<string | null>(null);
  private socket?: WebSocket;

  constructor(
    private customerService: CustomerService,
    private authService: AuthService,
    private sharedService: SharedService
  ) {}

  ngOnInit(): void {
    this.loadBookings();
    this.setupWebSocket();
  }

  ngOnDestroy(): void {
    if (this.socket) {
      this.socket.close();
    }
  }

  setupWebSocket(): void {
    try {
      const websocketUrl = `${environment.websocketBaseUrl}/ws-updates`;
      this.socket = new WebSocket(websocketUrl);
      this.socket.onmessage = (event) => {
        if (event.data === 'update') {
          this.loadBookings();
        }
      };
    } catch (e) {
      console.error('WebSocket connection failed', e);
    }
  }

  loadBookings(): void {
    this.isLoading.set(true);
    this.customerService.getBookings().subscribe({
      next: (data) => {
        this.myBookings.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.myBookings.set([]);
        this.isLoading.set(false);
      }
    });
  }

  activeBookings(): BookingDto[] {
    return this.myBookings().filter(b => b.status === 'REQUESTED' || b.status === 'ACCEPTED' || b.status === 'IN_TRANSIT' || b.status === 'REACHED_STOP');
  }

  historicalBookings(): BookingDto[] {
    return this.myBookings().filter(b => b.status === 'COMPLETED' || b.status === 'REJECTED' || b.status === 'CANCELLED');
  }

  // Location suggestions input handler
  onLocationInput(query: string, type: 'source' | 'dest'): void {
    if (!query || query.trim().length === 0) {
      if (type === 'source') this.sourceSuggestions.set([]);
      else this.destinationSuggestions.set([]);
      return;
    }

    this.sharedService.suggestLocations(query).subscribe({
      next: (suggestions) => {
        if (type === 'source') {
          this.sourceSuggestions.set(suggestions);
        } else {
          this.destinationSuggestions.set(suggestions);
        }
      },
      error: () => {
        // Fallback or ignore
      }
    });
  }

  selectLocation(val: string, type: 'source' | 'dest'): void {
    if (type === 'source') {
      this.searchSource = val;
      this.sourceSuggestions.set([]);
    } else {
      this.searchDestination = val;
      this.destinationSuggestions.set([]);
    }
  }

  onSearch(): void {
    if (!this.searchSource || !this.searchDestination || !this.searchCapacity || !this.searchCargoType) {
      this.message.set('Please fill in search filters.');
      return;
    }

    this.isLoading.set(true);
    this.searchResults.set([]);
    this.customerService.searchRoutes(this.searchSource, this.searchDestination, this.searchCapacity, this.searchCargoType).subscribe({
      next: (data) => {
        this.searchResults.set(data);
        this.isLoading.set(false);
        if (data.length === 0) {
          this.message.set('No matching compatible routes found.');
        } else {
          this.message.set(null);
        }
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Search query failed.');
      }
    });
  }

  onSelectRoute(route: RouteDto): void {
    this.selectedRoute.set(route);
    this.bookCapacity = this.searchCapacity;
  }

  onConfirmBooking(): void {
    const route = this.selectedRoute();
    if (!route || !route.id || !this.bookCapacity) {
      this.message.set('Invalid booking request.');
      return;
    }

    this.isLoading.set(true);
    this.customerService.bookCargoSpace(route.id, this.bookCapacity, this.searchCargoType, this.searchSource, this.searchDestination).subscribe({
      next: (booking) => {
        this.message.set(`Booking request created! Total cost: $${booking.totalCost.toFixed(2)}. Status: PENDING.`);
        this.selectedRoute.set(null);
        this.loadBookings();
        this.activeTab.set('bookings');
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to submit booking request.');
      }
    });
  }

  onTrackBooking(bookingId: number): void {
    this.trackedBookingId.set(bookingId);
    this.trackingHistory.set([]);
    this.isLoading.set(true);

    this.sharedService.getTrackingUpdates(bookingId).subscribe({
      next: (updates) => {
        this.trackingHistory.set(updates);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to fetch tracking history.');
      }
    });
  }

  onLogout(): void {
    this.authService.logout();
  }
}

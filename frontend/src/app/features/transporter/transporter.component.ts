import { Component, OnInit, OnDestroy, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TransporterService, TruckDto, RouteDto, BookingDto, RouteStopDto } from '../../core/services/transporter.service';
import { AuthService } from '../../core/services/auth.service';
import { SharedService, TrackingUpdate } from '../../core/services/shared.service';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-transporter',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transporter.component.html',
  styleUrls: ['./transporter.component.css']
})
export class TransporterComponent implements OnInit, OnDestroy {
  // Lists
  trucks = signal<TruckDto[]>([]);
  routes = signal<RouteDto[]>([]);
  bookings = signal<BookingDto[]>([]);

  // Forms model
  newTruck: TruckDto = { registrationNumber: '', vehicleType: 'Dry Van', totalCapacityKg: 5000 };
  newRoute: RouteDto = { truckId: 0, source: '', destination: '', departureDate: '', ratePerKm: 1.50, stops: [] };
  
  // Dynamic stops form array
  stopsList: RouteStopDto[] = [];

  // Tracking form model
  selectedBookingId = signal<number | null>(null);
  currentLocation = '';
  statusMessage = '';

  // Rejection modal state
  rejectingBookingId = signal<number | null>(null);
  rejectionReasonText = '';

  // Viewing tracking history timeline
  viewingTimelineBookingId = signal<number | null>(null);
  viewingTimelineUpdates = signal<TrackingUpdate[]>([]);

  // UI state
  activeTab = signal<'fleet' | 'routes' | 'bookings'>('fleet');
  isLoading = signal(false);
  message = signal<string | null>(null);
  private socket?: WebSocket;

  constructor(
    private transporterService: TransporterService,
    private authService: AuthService,
    private sharedService: SharedService
  ) {}

  ngOnInit(): void {
    this.loadAll();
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
          this.loadAll();
        }
      };
    } catch (e) {
      console.error('WebSocket connection failed', e);
    }
  }

  loadAll(): void {
    this.isLoading.set(true);
    this.transporterService.getTrucks().subscribe({
      next: (data) => this.trucks.set(data),
      error: () => this.message.set('Failed to load fleet.')
    });

    this.transporterService.getRoutes().subscribe({
      next: (data) => this.routes.set(data),
      error: () => this.message.set('Failed to load routes.')
    });

    this.transporterService.getIncomingBookings().subscribe({
      next: (data) => {
        this.bookings.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.bookings.set([]);
        this.isLoading.set(false);
      }
    });
  }

  activeBookings(): BookingDto[] {
    return this.bookings().filter(b => b.status === 'REQUESTED' || b.status === 'ACCEPTED' || b.status === 'IN_TRANSIT' || b.status === 'REACHED_STOP');
  }

  historicalBookings(): BookingDto[] {
    return this.bookings().filter(b => b.status === 'COMPLETED' || b.status === 'REJECTED' || b.status === 'CANCELLED');
  }

  addStopInput(): void {
    this.stopsList.push({ location: '', distanceFromPreviousKm: 100 });
  }

  removeStopInput(index: number): void {
    this.stopsList.splice(index, 1);
  }

  onAddTruck(): void {
    if (!this.newTruck.registrationNumber || !this.newTruck.vehicleType || !this.newTruck.totalCapacityKg) {
      this.message.set('Please fill in all truck details.');
      return;
    }

    this.transporterService.addTruck(this.newTruck).subscribe({
      next: () => {
        this.message.set('Truck registered successfully.');
        this.newTruck = { registrationNumber: '', vehicleType: 'Dry Van', totalCapacityKg: 5000 };
        this.loadAll();
      },
      error: (err) => {
        this.message.set(err.error || 'Failed to register truck.');
      }
    });
  }

  onPublishRoute(): void {
    if (!this.newRoute.truckId || !this.newRoute.source || !this.newRoute.destination || !this.newRoute.departureDate) {
      this.message.set('Please fill in all route details.');
      return;
    }

    this.newRoute.truckId = Number(this.newRoute.truckId);
    this.newRoute.ratePerKm = Number(this.newRoute.ratePerKm);

    // Filter out blank stops and cast distance
    const filteredStops = this.stopsList
      .filter(s => s.location && s.location.trim().length > 0)
      .map(s => ({
        location: s.location.trim(),
        distanceFromPreviousKm: Number(s.distanceFromPreviousKm)
      }));

    this.newRoute.stops = filteredStops;

    this.transporterService.publishRoute(this.newRoute).subscribe({
      next: () => {
        this.message.set('Route published successfully.');
        this.newRoute = { truckId: 0, source: '', destination: '', departureDate: '', ratePerKm: 1.50, stops: [] };
        this.stopsList = [];
        this.loadAll();
      },
      error: (err) => {
        this.message.set(err.error || 'Failed to publish route.');
      }
    });
  }

  onUpdateBooking(bookingId: number, status: 'ACCEPTED' | 'CANCELLED'): void {
    this.isLoading.set(true);
    this.transporterService.updateBookingStatus(bookingId, status).subscribe({
      next: (res) => {
        this.message.set(res);
        this.loadAll();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to update booking status.');
      }
    });
  }

  onDeclineClick(bookingId: number): void {
    this.rejectingBookingId.set(bookingId);
    this.rejectionReasonText = '';
  }

  onSubmitRejection(): void {
    const bookingId = this.rejectingBookingId();
    const reason = this.rejectionReasonText.trim();
    if (!bookingId || !reason) {
      this.message.set('Please provide a rejection reason.');
      return;
    }

    this.isLoading.set(true);
    this.transporterService.updateBookingStatus(bookingId, 'REJECTED', reason).subscribe({
      next: (res) => {
        this.message.set(res);
        this.rejectingBookingId.set(null);
        this.loadAll();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to decline booking.');
      }
    });
  }

  onSelectBookingForTracking(bookingId: number): void {
    this.selectedBookingId.set(bookingId);
    this.currentLocation = '';
    this.statusMessage = '';
  }

  onSubmitTracking(): void {
    const bookingId = this.selectedBookingId();
    if (!bookingId || !this.currentLocation || !this.statusMessage) {
      this.message.set('Please fill in all tracking details.');
      return;
    }

    this.transporterService.addTrackingUpdate({
      bookingId,
      currentLocation: this.currentLocation,
      statusMessage: this.statusMessage
    }).subscribe({
      next: () => {
        this.message.set('Tracking update posted successfully.');
        this.selectedBookingId.set(null);
      },
      error: (err) => {
        this.message.set(err.error || 'Failed to post tracking update.');
      }
    });
  }

  onViewTimeline(bookingId: number): void {
    this.isLoading.set(true);
    this.sharedService.getTrackingUpdates(bookingId).subscribe({
      next: (data) => {
        this.viewingTimelineBookingId.set(bookingId);
        this.viewingTimelineUpdates.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to retrieve cargo tracking timeline.');
      }
    });
  }

  getBookingById(id: number): BookingDto | undefined {
    return this.bookings().find(b => b.id === id);
  }

  isCompletionSuggested(booking: BookingDto): boolean {
    if (!booking) return false;
    const isDest = this.currentLocation.trim().toLowerCase() === booking.destination.trim().toLowerCase();
    const isReached = this.statusMessage.trim().toLowerCase().includes('reached') || 
                      this.statusMessage.trim().toLowerCase().includes('delivered');
    return isDest && isReached;
  }

  markBookingCompleted(bookingId: number): void {
    this.isLoading.set(true);
    this.transporterService.updateBookingStatus(bookingId, 'COMPLETED' as any).subscribe({
      next: (res) => {
        this.message.set('Trip marked as COMPLETED successfully.');
        this.selectedBookingId.set(null);
        this.loadAll();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to complete trip.');
      }
    });
  }

  onLogout(): void {
    this.authService.logout();
  }
}

import { Component, OnInit, OnDestroy, signal } from '@angular/core';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService, TransporterDocDto, User, Truck, TripDetailsDto } from '../../core/services/admin.service';
import { BookingDto } from '../../core/services/transporter.service';
import { AuthService } from '../../core/services/auth.service';
import { SharedService, TrackingUpdate } from '../../core/services/shared.service';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.component.html',
  styleUrls: ['./admin.component.css']
})
export class AdminComponent implements OnInit, OnDestroy {
  // Navigation & Tab status
  currentTab = signal<'requests' | 'users' | 'fleet' | 'tracking' | 'trips'>('requests');

  // Lists
  transporters = signal<TransporterDocDto[]>([]);
  users = signal<User[]>([]);
  fleet = signal<Truck[]>([]);
  trips = signal<TripDetailsDto[]>([]);

  // Search & Shared Tracking
  searchBookingId = signal<string>('');
  trackingUpdates = signal<TrackingUpdate[]>([]);
  searchError = signal<string | null>(null);
  
  // Trip monitor filters and detail profile signals
  tripsFilter = signal<'all' | 'active' | 'historical'>('all');
  searchedBooking = signal<BookingDto | null>(null);
  searchedTrip = signal<TripDetailsDto | null>(null);

  // States
  isLoading = signal(false);
  message = signal<string | null>(null);
  private socket?: WebSocket;

  // Modals / Editing states
  editingUser = signal<User | null>(null);
  editingTruck = signal<Truck | null>(null);
  passwordResetUser = signal<User | null>(null);
  newPassword = signal<string>('');
  
  // Trip Detail modal overlay
  selectedTrip = signal<TripDetailsDto | null>(null);
  selectedDocumentUrl = signal<SafeResourceUrl | null>(null);

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private sharedService: SharedService,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    this.loadData();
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
          this.loadData();
        }
      };
    } catch (e) {
      console.error('WebSocket connection failed', e);
    }
  }

  loadData(): void {
    const tab = this.currentTab();
    if (tab === 'requests') {
      this.loadTransporters();
    } else if (tab === 'users') {
      this.loadUsers();
    } else if (tab === 'fleet') {
      this.loadFleet();
    } else if (tab === 'trips') {
      this.loadTrips();
    }
  }

  setTab(tab: 'requests' | 'users' | 'fleet' | 'tracking' | 'trips'): void {
    this.currentTab.set(tab);
    this.message.set(null);
    this.loadData();
  }

  // 1. Transporter Verification Requests
  loadTransporters(): void {
    this.isLoading.set(true);
    this.adminService.getTransporters().subscribe({
      next: (data) => {
        this.transporters.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to load transporters list.');
      }
    });
  }

  onVerify(userId: number, status: 'APPROVED' | 'REJECTED'): void {
    this.isLoading.set(true);
    this.adminService.verifyTransporter(userId, status).subscribe({
      next: (res) => {
        this.message.set(res);
        this.loadTransporters();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to update verification status.');
      }
    });
  }

  openDocumentPreview(docUrl: string): void {
    if (!docUrl) {
        this.message.set('No verification document is available.');
        return;
    }

    window.open(docUrl, '_blank', 'noopener,noreferrer');
}

  closeDocumentPreview(): void {
    this.selectedDocumentUrl.set(null);
  }

  // 2. User Management
  loadUsers(): void {
    this.isLoading.set(true);
    this.adminService.getUsers().subscribe({
      next: (data) => {
        this.users.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to load users list.');
      }
    });
  }

  onEditUser(user: User): void {
    this.editingUser.set({ ...user });
  }

  onSaveUser(): void {
    const userToSave = this.editingUser();
    if (!userToSave) return;
    this.isLoading.set(true);
    this.adminService.updateUser(userToSave.id, userToSave).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.message.set('User account details updated successfully.');
        this.editingUser.set(null);
        this.loadUsers();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to update user.');
      }
    });
  }

  onResetPasswordClick(user: User): void {
    this.passwordResetUser.set(user);
    this.newPassword.set('');
  }

  onSavePassword(): void {
    const user = this.passwordResetUser();
    const pwd = this.newPassword().trim();
    if (!user || !pwd) return;

    this.isLoading.set(true);
    this.adminService.resetPassword(user.id, pwd).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        this.message.set(res);
        this.passwordResetUser.set(null);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to reset password.');
      }
    });
  }

  // 3. Fleet Management
  loadFleet(): void {
    this.isLoading.set(true);
    this.adminService.getTrucks().subscribe({
      next: (data) => {
        this.fleet.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to load fleet trucks list.');
      }
    });
  }

  onEditTruck(truck: Truck): void {
    this.editingTruck.set({ ...truck });
  }

  onSaveTruck(): void {
    const truckToSave = this.editingTruck();
    if (!truckToSave) return;

    this.isLoading.set(true);
    this.adminService.updateTruck(truckToSave.id, truckToSave).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.message.set('Truck details updated successfully.');
        this.editingTruck.set(null);
        this.loadFleet();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.message.set(err.error || 'Failed to update truck.');
      }
    });
  }

  onDeleteTruck(truckId: number): void {
    if (!confirm('Are you sure you want to delete this truck from the system?')) return;

    this.isLoading.set(true);
    this.adminService.deleteTruck(truckId).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.message.set('Truck deleted successfully.');
        this.loadFleet();
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to delete truck. Check if it is bound to active routes.');
      }
    });
  }

  // 4. Shared Cargo Tracking
  onSearchTracking(): void {
    const bookingId = Number(this.searchBookingId().trim());
    if (!bookingId || isNaN(bookingId)) {
      this.searchError.set('Please enter a valid numeric Booking ID.');
      this.trackingUpdates.set([]);
      this.searchedBooking.set(null);
      this.searchedTrip.set(null);
      return;
    }

    this.isLoading.set(true);
    this.searchError.set(null);
    this.searchedBooking.set(null);
    this.searchedTrip.set(null);

    this.sharedService.getTrackingUpdates(bookingId).subscribe({
      next: (data) => {
        this.trackingUpdates.set(data);
        this.isLoading.set(false);

        if (this.trips().length === 0) {
          this.adminService.getTrips().subscribe(allTrips => {
            this.trips.set(allTrips);
            this.findMatchingBookingAndTrip(bookingId);
          });
        } else {
          this.findMatchingBookingAndTrip(bookingId);
        }

        if (data.length === 0 && !this.searchedBooking()) {
          this.searchError.set('No records found for this Booking ID.');
        }
      },
      error: () => {
        this.isLoading.set(false);
        this.trackingUpdates.set([]);
        this.searchError.set('Failed to retrieve tracking data. Ensure the Booking ID exists.');
      }
    });
  }

  findMatchingBookingAndTrip(bookingId: number): void {
    const trip = this.trips().find(t => t.bookings.some(b => b.id === bookingId));
    if (trip) {
      this.searchedTrip.set(trip);
      const booking = trip.bookings.find(b => b.id === bookingId);
      if (booking) {
        this.searchedBooking.set(booking);
      }
    }
  }

  filteredTrips(): TripDetailsDto[] {
    const filter = this.tripsFilter();
    const allTrips = this.trips();
    if (filter === 'all') return allTrips;

    return allTrips.filter(trip => {
      const hasActiveBookings = trip.bookings.some(b => b.status === 'REQUESTED' || b.status === 'ACCEPTED' || b.status === 'IN_TRANSIT' || b.status === 'REACHED_STOP');
      const isRouteFuture = new Date(trip.route.departureDate) >= new Date();
      const isActive = hasActiveBookings || isRouteFuture;
      return filter === 'active' ? isActive : !isActive;
    });
  }

  // 5. Trip Monitoring (New tab)
  loadTrips(): void {
    this.isLoading.set(true);
    this.adminService.getTrips().subscribe({
      next: (data) => {
        this.trips.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.message.set('Failed to load trips.');
      }
    });
  }

  onViewTripDetails(trip: TripDetailsDto): void {
    this.selectedTrip.set(trip);
  }

  onLogout(): void {
    this.authService.logout();
  }

  
}

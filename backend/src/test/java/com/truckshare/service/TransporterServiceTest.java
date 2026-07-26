package com.truckshare.service;

import com.truckshare.dto.BookingDto;
import com.truckshare.dto.RouteDto;
import com.truckshare.entity.*;
import com.truckshare.repository.BookingRepository;
import com.truckshare.repository.RouteRepository;
import com.truckshare.repository.TruckRepository;
import com.truckshare.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TransporterServiceTest {

    @Mock
    private TruckRepository truckRepository;

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransporterService transporterService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testUpdateBookingStatusToAccepted_updatesStatusAndCapacity() {
        // Arrange
        Long transporterId = 1L;
        Long bookingId = 100L;
        Long routeId = 200L;
        Long truckId = 300L;

        Truck truck = Truck.builder()
                .id(truckId)
                .transporterId(transporterId)
                .registrationNumber("ABC-123")
                .vehicleType("Dry Van")
                .totalCapacityKg(1000.0)
                .build();

        Route route = Route.builder()
                .id(routeId)
                .truckId(truckId)
                .source("NYC")
                .destination("BOS")
                .departureDate(LocalDate.now().plusDays(2))
                .totalCapacityKg(1000.0)
                .availableCapacityKg(1000.0)
                .build();

        Booking booking = Booking.builder()
                .id(bookingId)
                .customerId(5L)
                .routeId(routeId)
                .bookedCapacityKg(300.0)
                .status(BookingStatus.REQUESTED)
                .totalCost(150.0)
                .cargoType(CargoType.DRY_VAN)
                .build();

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(truckRepository.findById(truckId)).thenReturn(Optional.of(truck));

        // Act
        transporterService.updateBookingStatus(bookingId, BookingStatus.ACCEPTED, null, transporterId);

        // Assert
        assertEquals(BookingStatus.ACCEPTED, booking.getStatus());
        assertEquals(700.0, route.getAvailableCapacityKg());
        verify(bookingRepository, times(1)).save(booking);
        verify(routeRepository, times(1)).save(route);
    }

    @Test
    public void testUpdateBookingStatusFromAcceptedToCancelled_restoresCapacity() {
        // Arrange
        Long transporterId = 1L;
        Long bookingId = 100L;
        Long routeId = 200L;
        Long truckId = 300L;

        Truck truck = Truck.builder()
                .id(truckId)
                .transporterId(transporterId)
                .registrationNumber("ABC-123")
                .vehicleType("Dry Van")
                .totalCapacityKg(1000.0)
                .build();

        Route route = Route.builder()
                .id(routeId)
                .truckId(truckId)
                .source("NYC")
                .destination("BOS")
                .departureDate(LocalDate.now().plusDays(2))
                .totalCapacityKg(1000.0)
                .availableCapacityKg(700.0) // Capacity is already reduced by 300.0
                .build();

        Booking booking = Booking.builder()
                .id(bookingId)
                .customerId(5L)
                .routeId(routeId)
                .bookedCapacityKg(300.0)
                .status(BookingStatus.ACCEPTED)
                .totalCost(150.0)
                .cargoType(CargoType.DRY_VAN)
                .build();

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(truckRepository.findById(truckId)).thenReturn(Optional.of(truck));

        // Act
        transporterService.updateBookingStatus(bookingId, BookingStatus.CANCELLED, null, transporterId);

        // Assert
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(1000.0, route.getAvailableCapacityKg()); // Capacity restored
        verify(bookingRepository, times(1)).save(booking);
        verify(routeRepository, times(1)).save(route);
    }

    @Test
    public void testUpdateBookingStatusToAccepted_insufficientCapacity_throwsException() {
        // Arrange
        Long transporterId = 1L;
        Long bookingId = 100L;
        Long routeId = 200L;
        Long truckId = 300L;

        Truck truck = Truck.builder()
                .id(truckId)
                .transporterId(transporterId)
                .vehicleType("Dry Van")
                .build();

        Route route = Route.builder()
                .id(routeId)
                .truckId(truckId)
                .availableCapacityKg(200.0)
                .build();

        Booking booking = Booking.builder()
                .id(bookingId)
                .routeId(routeId)
                .bookedCapacityKg(300.0)
                .status(BookingStatus.REQUESTED)
                .cargoType(CargoType.DRY_VAN)
                .build();

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(truckRepository.findById(truckId)).thenReturn(Optional.of(truck));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            transporterService.updateBookingStatus(bookingId, BookingStatus.ACCEPTED, null, transporterId);
        });
        assertEquals(BookingStatus.REQUESTED, booking.getStatus()); // Status unchanged
        assertEquals(200.0, route.getAvailableCapacityKg()); // Capacity unchanged
    }

    @Test
    public void testUpdateBookingStatusToRejected_mandatesReason() {
        // Arrange
        Long transporterId = 1L;
        Long bookingId = 100L;
        Long routeId = 200L;
        Long truckId = 300L;

        Truck truck = Truck.builder()
                .id(truckId)
                .transporterId(transporterId)
                .build();

        Route route = Route.builder()
                .id(routeId)
                .truckId(truckId)
                .build();

        Booking booking = Booking.builder()
                .id(bookingId)
                .routeId(routeId)
                .status(BookingStatus.REQUESTED)
                .build();

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(truckRepository.findById(truckId)).thenReturn(Optional.of(truck));

        // Act & Assert: Throw exception on missing reason
        assertThrows(IllegalArgumentException.class, () -> {
            transporterService.updateBookingStatus(bookingId, BookingStatus.REJECTED, null, transporterId);
        });

        // Act & Assert: Succeed when reason is provided
        transporterService.updateBookingStatus(bookingId, BookingStatus.REJECTED, "Capacity full", transporterId);
        assertEquals(BookingStatus.REJECTED, booking.getStatus());
        assertEquals("Capacity full", booking.getRejectionReason());
    }

    @Test
    public void testUpdateBookingStatusToAccepted_incompatibleCargo_throwsException() {
        // Arrange
        Long transporterId = 1L;
        Long bookingId = 100L;
        Long routeId = 200L;
        Long truckId = 300L;

        Truck truck = Truck.builder()
                .id(truckId)
                .transporterId(transporterId)
                .vehicleType("Dry Van") // Incompatible with LIQUID cargo
                .build();

        Route route = Route.builder()
                .id(routeId)
                .truckId(truckId)
                .availableCapacityKg(1000.0)
                .build();

        Booking booking = Booking.builder()
                .id(bookingId)
                .routeId(routeId)
                .bookedCapacityKg(300.0)
                .status(BookingStatus.REQUESTED)
                .cargoType(CargoType.LIQUID) // Liquid requires Tanker
                .build();

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(truckRepository.findById(truckId)).thenReturn(Optional.of(truck));

        // Act & Assert: Throw exception on safety check violation
        assertThrows(IllegalStateException.class, () -> {
            transporterService.updateBookingStatus(bookingId, BookingStatus.ACCEPTED, null, transporterId);
        });
        assertEquals(BookingStatus.REQUESTED, booking.getStatus()); // Remains requested
    }
}

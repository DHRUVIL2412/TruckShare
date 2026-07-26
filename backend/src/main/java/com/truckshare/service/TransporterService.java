package com.truckshare.service;

import com.truckshare.config.UpdateHandler;
import com.truckshare.dto.BookingDto;
import com.truckshare.dto.RouteDto;
import com.truckshare.dto.RouteStopDto;
import com.truckshare.dto.TruckDto;
import com.truckshare.entity.*;
import com.truckshare.repository.BookingRepository;
import com.truckshare.repository.RouteRepository;
import com.truckshare.repository.TruckRepository;
import com.truckshare.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransporterService {

    private final TruckRepository truckRepository;
    private final RouteRepository routeRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public TransporterService(TruckRepository truckRepository,
                              RouteRepository routeRepository,
                              BookingRepository bookingRepository,
                              UserRepository userRepository) {
        this.truckRepository = truckRepository;
        this.routeRepository = routeRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    public TruckDto addTruck(TruckDto dto, Long transporterId) {
        Truck truck = Truck.builder()
                .transporterId(transporterId)
                .registrationNumber(dto.getRegistrationNumber())
                .vehicleType(dto.getVehicleType())
                .totalCapacityKg(dto.getTotalCapacityKg())
                .build();
        Truck saved = truckRepository.save(truck);
        return mapToTruckDto(saved);
    }

    public List<TruckDto> getTrucks(Long transporterId) {
        return truckRepository.findByTransporterId(transporterId).stream()
                .map(this::mapToTruckDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public RouteDto publishRoute(RouteDto dto, Long transporterId) {
        Truck truck = truckRepository.findById(dto.getTruckId())
                .orElseThrow(() -> new IllegalArgumentException("Truck not found"));

        if (!truck.getTransporterId().equals(transporterId)) {
            throw new IllegalArgumentException("Unauthorized to use this truck");
        }

        // Map list-based RouteStops and accumulate segment distances
        List<RouteStop> stops = new ArrayList<>();
        int totalDistance = 0;
        if (dto.getStops() != null) {
            for (RouteStopDto stopDto : dto.getStops()) {
                if (stopDto.getLocation() != null && !stopDto.getLocation().trim().isEmpty()) {
                    int distFromPrev = stopDto.getDistanceFromPreviousKm() != null ? stopDto.getDistanceFromPreviousKm() : 0;
                    stops.add(new RouteStop(stopDto.getLocation().trim(), distFromPrev));
                    totalDistance += distFromPrev;
                }
            }
        }

        if (totalDistance <= 0) {
            totalDistance = CustomerService.getDistance(dto.getSource(), dto.getDestination());
        }

        Route route = Route.builder()
                .truckId(dto.getTruckId())
                .source(dto.getSource())
                .destination(dto.getDestination())
                .departureDate(dto.getDepartureDate())
                .totalCapacityKg(truck.getTotalCapacityKg())
                .availableCapacityKg(truck.getTotalCapacityKg())
                .ratePerKm(dto.getRatePerKm() != null ? dto.getRatePerKm() : 1.50)
                .stops(stops)
                .distanceKm(totalDistance)
                .build();

        Route saved = routeRepository.save(route);
        return mapToRouteDto(saved, truck.getRegistrationNumber());
    }

    public List<RouteDto> getRoutes(Long transporterId) {
        return routeRepository.findByTransporterId(transporterId).stream()
                .map(r -> {
                    Truck truck = truckRepository.findById(r.getTruckId()).orElse(null);
                    String regNum = truck != null ? truck.getRegistrationNumber() : "Unknown";
                    return mapToRouteDto(r, regNum);
                })
                .collect(Collectors.toList());
    }

    public List<BookingDto> getIncomingBookings(Long transporterId) {
        List<Booking> bookings = bookingRepository.findIncomingBookings(transporterId);
        return bookings.stream()
                .map(this::mapToBookingDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateBookingStatus(Long bookingId, BookingStatus newStatus, String reason, Long transporterId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        Route route = routeRepository.findById(booking.getRouteId())
                .orElseThrow(() -> new IllegalArgumentException("Associated route not found"));

        Truck truck = truckRepository.findById(route.getTruckId())
                .orElseThrow(() -> new IllegalArgumentException("Associated truck not found"));

        if (!truck.getTransporterId().equals(transporterId)) {
            throw new IllegalArgumentException("Unauthorized action for this booking");
        }

        BookingStatus oldStatus = booking.getStatus();
        if (oldStatus == newStatus) {
            return;
        }

        // Validate cargo safety on approval
        if (newStatus == BookingStatus.ACCEPTED) {
            if (!CustomerService.isCompatible(booking.getCargoType(), truck.getVehicleType())) {
                throw new IllegalStateException("Vehicle type '" + truck.getVehicleType() + "' is incompatible with cargo type '" + booking.getCargoType() + "'");
            }
        }

        // Dynamic Capacity updates
        if (newStatus == BookingStatus.ACCEPTED) {
            if (route.getAvailableCapacityKg() < booking.getBookedCapacityKg()) {
                throw new IllegalStateException("Insufficient capacity available on this route");
            }
            route.setAvailableCapacityKg(route.getAvailableCapacityKg() - booking.getBookedCapacityKg());
        } else if (oldStatus == BookingStatus.ACCEPTED && (newStatus == BookingStatus.CANCELLED || newStatus == BookingStatus.REJECTED)) {
            route.setAvailableCapacityKg(route.getAvailableCapacityKg() + booking.getBookedCapacityKg());
        }

        if (newStatus == BookingStatus.REJECTED) {
            if (reason == null || reason.trim().isEmpty()) {
                throw new IllegalArgumentException("Rejection reason is required");
            }
            booking.setRejectionReason(reason);
        }

        booking.setStatus(newStatus);
        bookingRepository.save(booking);
        routeRepository.save(route);

        // Notify client subscribers
        UpdateHandler.broadcast("update");
    }

    private TruckDto mapToTruckDto(Truck truck) {
        return TruckDto.builder()
                .id(truck.getId())
                .registrationNumber(truck.getRegistrationNumber())
                .vehicleType(truck.getVehicleType())
                .totalCapacityKg(truck.getTotalCapacityKg())
                .build();
    }

    private RouteDto mapToRouteDto(Route route, String regNum) {
        return RouteDto.builder()
                .id(route.getId())
                .truckId(route.getTruckId())
                .truckRegistrationNumber(regNum)
                .source(route.getSource())
                .destination(route.getDestination())
                .departureDate(route.getDepartureDate())
                .totalCapacityKg(route.getTotalCapacityKg())
                .availableCapacityKg(route.getAvailableCapacityKg())
                .ratePerKm(route.getRatePerKm())
                .stops(CustomerService.mapToStopDtos(route.getStops()))
                .distanceKm(route.getDistanceKm())
                .build();
    }

    private BookingDto mapToBookingDto(Booking booking) {
        User customer = userRepository.findById(booking.getCustomerId()).orElse(null);

        return BookingDto.builder()
                .id(booking.getId())
                .customerId(booking.getCustomerId())
                .customerEmail(customer != null ? customer.getEmail() : "N/A")
                .routeId(booking.getRouteId())
                .bookedCapacityKg(booking.getBookedCapacityKg())
                .status(booking.getStatus())
                .totalCost(booking.getTotalCost())
                .source(booking.getSource())
                .destination(booking.getDestination())
                .departureDate(routeRepository.findById(booking.getRouteId()).map(Route::getDepartureDate).orElse(null))
                .cargoType(booking.getCargoType())
                .rejectionReason(booking.getRejectionReason())
                .build();
    }
}

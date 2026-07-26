package com.truckshare.service;

import com.truckshare.dto.BookingDto;
import com.truckshare.dto.BookingRequest;
import com.truckshare.dto.RouteDto;
import com.truckshare.dto.RouteStopDto;
import com.truckshare.entity.*;
import com.truckshare.repository.BookingRepository;
import com.truckshare.repository.RouteRepository;
import com.truckshare.repository.TruckRepository;
import com.truckshare.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final RouteRepository routeRepository;
    private final BookingRepository bookingRepository;
    private final TruckRepository truckRepository;
    private final UserRepository userRepository;

    public CustomerService(RouteRepository routeRepository,
                           BookingRepository bookingRepository,
                           TruckRepository truckRepository,
                           UserRepository userRepository) {
        this.routeRepository = routeRepository;
        this.bookingRepository = bookingRepository;
        this.truckRepository = truckRepository;
        this.userRepository = userRepository;
    }

    public static class RouteSegmentDetail {
        public boolean valid;
        public int distanceKm;

        public RouteSegmentDetail(boolean valid, int distanceKm) {
            this.valid = valid;
            this.distanceKm = distanceKm;
        }
    }

    public static RouteSegmentDetail getRouteSegmentDetail(Route route, String source, String destination) {
        if (source == null || destination == null) {
            return new RouteSegmentDetail(false, 0);
        }

        String src = source.trim().toLowerCase();
        String dest = destination.trim().toLowerCase();

        // Build sequential list of locations: source -> stops list -> destination
        List<String> locations = new ArrayList<>();
        locations.add(route.getSource().trim().toLowerCase());
        if (route.getStops() != null) {
            for (RouteStop stop : route.getStops()) {
                locations.add(stop.getLocation().trim().toLowerCase());
            }
        }

        String routeDest = route.getDestination().trim().toLowerCase();
        if (!locations.contains(routeDest)) {
            locations.add(routeDest);
        }

        int srcIndex = locations.indexOf(src);
        int destIndex = locations.indexOf(dest);

        // One-Way Directional Logic: Index validation
        if (srcIndex == -1 || destIndex == -1 || destIndex <= srcIndex) {
            return new RouteSegmentDetail(false, 0);
        }

        // Build list of sequential segment distances
        List<Integer> segmentDistances = new ArrayList<>();
        segmentDistances.add(0); // Index 0 (source)

        if (route.getStops() != null) {
            for (RouteStop stop : route.getStops()) {
                segmentDistances.add(stop.getDistanceFromPreviousKm() != null ? stop.getDistanceFromPreviousKm() : 0);
            }
        }

        if (segmentDistances.size() < locations.size()) {
            int diff = locations.size() - segmentDistances.size();
            for (int i = 0; i < diff; i++) {
                segmentDistances.add(route.getDistanceKm() != null ? route.getDistanceKm() : 1);
            }
        }

        // Sum segment distances from srcIndex + 1 to destIndex
        int totalDistance = 0;
        for (int i = srcIndex + 1; i <= destIndex; i++) {
            if (i < segmentDistances.size()) {
                totalDistance += segmentDistances.get(i);
            }
        }

        return new RouteSegmentDetail(true, Math.max(1, totalDistance));
    }

    public List<RouteDto> searchRoutes(String source, String destination, Double capacity, CargoType cargoType) {
        List<Route> allRoutes = routeRepository.findAll();

        return allRoutes.stream()
                .filter(r -> {
                    if (r.getAvailableCapacityKg() < capacity) return false;

                    Truck truck = truckRepository.findById(r.getTruckId()).orElse(null);
                    if (truck == null) return false;
                    if (!isCompatible(cargoType, truck.getVehicleType())) return false;

                    // Sequential direction validation
                    RouteSegmentDetail segment = getRouteSegmentDetail(r, source, destination);
                    return segment.valid;
                })
                .map(r -> {
                    Truck truck = truckRepository.findById(r.getTruckId()).orElse(null);
                    String regNum = truck != null ? truck.getRegistrationNumber() : "Unknown";
                    RouteSegmentDetail segment = getRouteSegmentDetail(r, source, destination);

                    return RouteDto.builder()
                            .id(r.getId())
                            .truckId(r.getTruckId())
                            .truckRegistrationNumber(regNum)
                            .source(r.getSource())
                            .destination(r.getDestination())
                            .departureDate(r.getDepartureDate())
                            .totalCapacityKg(r.getTotalCapacityKg())
                            .availableCapacityKg(r.getAvailableCapacityKg())
                            .ratePerKm(r.getRatePerKm())
                            .stops(mapToStopDtos(r.getStops()))
                            .distanceKm(segment.distanceKm)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingDto bookCargoSpace(BookingRequest request, Long customerId) {
        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new IllegalArgumentException("Route not found"));

        if (route.getAvailableCapacityKg() < request.getBookedCapacityKg()) {
            throw new IllegalArgumentException("Insufficient capacity available on this route");
        }

        Truck truck = truckRepository.findById(route.getTruckId())
                .orElseThrow(() -> new IllegalArgumentException("Associated truck not found"));

        if (!isCompatible(request.getCargoType(), truck.getVehicleType())) {
            throw new IllegalArgumentException("Vehicle type '" + truck.getVehicleType() + "' is incompatible with cargo type '" + request.getCargoType() + "'");
        }

        String reqSrc = request.getSource() != null ? request.getSource().trim() : route.getSource().trim();
        String reqDest = request.getDestination() != null ? request.getDestination().trim() : route.getDestination().trim();

        // Validate route direction and indices
        RouteSegmentDetail segment = getRouteSegmentDetail(route, reqSrc, reqDest);
        if (!segment.valid) {
            throw new IllegalArgumentException("Invalid route direction. Travel is only allowed from source to destination in sequential order.");
        }

        double rate = route.getRatePerKm() != null ? route.getRatePerKm() : 1.50;
        double totalCost = segment.distanceKm * rate * (request.getBookedCapacityKg() / 1000.0);

        Booking booking = Booking.builder()
                .customerId(customerId)
                .routeId(request.getRouteId())
                .bookedCapacityKg(request.getBookedCapacityKg())
                .status(BookingStatus.REQUESTED) // REQUESTED
                .totalCost(totalCost)
                .cargoType(request.getCargoType() != null ? request.getCargoType() : CargoType.DRY_VAN)
                .source(reqSrc)
                .destination(reqDest)
                .build();

        Booking saved = bookingRepository.save(booking);
        return mapToBookingDto(saved);
    }

    public List<BookingDto> getBookings(Long customerId) {
        return bookingRepository.findByCustomerId(customerId).stream()
                .map(this::mapToBookingDto)
                .collect(Collectors.toList());
    }

    public static boolean isCompatible(CargoType cargoType, String vehicleType) {
        if (cargoType == null) return true;
        if (vehicleType == null) return false;
        String type = vehicleType.toUpperCase();
        if (cargoType == CargoType.LIQUID || cargoType == CargoType.FUEL) {
            return type.contains("TANKER");
        }
        if (cargoType == CargoType.REFRIGERATED) {
            return type.contains("REFRIGERATED") || type.contains("REEFER") || type.contains("BOX");
        }
        if (cargoType == CargoType.DRY_VAN) {
            return !type.contains("TANKER");
        }
        return true;
    }

    public static int getDistance(String source, String dest) {
        if (source == null || dest == null) return 1;
        String s = source.trim().toLowerCase();
        String d = dest.trim().toLowerCase();
        if (s.equals(d)) return 1;
        int hash = Math.abs((s + " to " + d).hashCode());
        int distance = (hash % 1450) + 50;
        return Math.max(1, distance);
    }

    public static List<RouteStopDto> mapToStopDtos(List<RouteStop> stops) {
        if (stops == null) return Collections.emptyList();
        return stops.stream()
                .map(s -> new RouteStopDto(s.getLocation(), s.getDistanceFromPreviousKm()))
                .collect(Collectors.toList());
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

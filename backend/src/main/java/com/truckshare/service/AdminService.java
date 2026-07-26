package com.truckshare.service;

import com.truckshare.dto.*;
import com.truckshare.entity.*;
import com.truckshare.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final TransporterDocRepository docRepository;
    private final TruckRepository truckRepository;
    private final RouteRepository routeRepository;
    private final BookingRepository bookingRepository;
    private final TrackingUpdateRepository trackingUpdateRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, 
                        TransporterDocRepository docRepository,
                        TruckRepository truckRepository,
                        RouteRepository routeRepository,
                        BookingRepository bookingRepository,
                        TrackingUpdateRepository trackingUpdateRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.docRepository = docRepository;
        this.truckRepository = truckRepository;
        this.routeRepository = routeRepository;
        this.bookingRepository = bookingRepository;
        this.trackingUpdateRepository = trackingUpdateRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<TransporterVerificationDto> getTransportersToVerify() {
        List<User> transporters = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.TRANSPORTER)
                .collect(Collectors.toList());

        return transporters.stream().map(u -> {
            TransporterDoc doc = docRepository.findByUserId(u.getId()).orElse(null);
            return TransporterVerificationDto.builder()
                    .userId(u.getId())
                    .email(u.getEmail())
                    .licenseNumber(doc != null ? doc.getLicenseNumber() : "N/A")
                    .verificationDocUrl(doc != null ? doc.getVerificationDocUrl() : "N/A")
                    .status(u.getVerificationStatus())
                    .build();
        }).collect(Collectors.toList());
    }

    @Transactional
    public void verifyTransporter(Long userId, VerificationStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != Role.TRANSPORTER) {
            throw new IllegalArgumentException("User is not a Transporter");
        }

        user.setVerificationStatus(status);
        userRepository.save(user);

        TransporterDoc doc = docRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Transporter documents not found"));
        doc.setStatus(status);
        docRepository.save(doc);
    }

    // --- USER MANAGEMENT ---
    public List<User> getAllUsers() {
        return userRepository.findAll().stream()
                .peek(u -> u.setPassword("[PROTECTED]"))
                .collect(Collectors.toList());
    }

    @Transactional
    public User updateUser(Long userId, User updatedUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setEmail(updatedUser.getEmail());
        user.setRole(updatedUser.getRole());
        user.setVerificationStatus(updatedUser.getVerificationStatus());

        User saved = userRepository.save(user);

        // Sync TransporterDoc status if it's a Transporter
        if (saved.getRole() == Role.TRANSPORTER) {
            docRepository.findByUserId(userId).ifPresent(doc -> {
                doc.setStatus(saved.getVerificationStatus());
                docRepository.save(doc);
            });
        }

        saved.setPassword("[PROTECTED]");
        return saved;
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // --- FLEET MANAGEMENT ---
    public List<TruckDto> getAllTrucks() {
        return truckRepository.findAll().stream()
                .map(t -> TruckDto.builder()
                        .id(t.getId())
                        .registrationNumber(t.getRegistrationNumber())
                        .vehicleType(t.getVehicleType())
                        .totalCapacityKg(t.getTotalCapacityKg())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public TruckDto updateTruck(Long truckId, TruckDto dto) {
        Truck truck = truckRepository.findById(truckId)
                .orElseThrow(() -> new IllegalArgumentException("Truck not found"));

        truck.setRegistrationNumber(dto.getRegistrationNumber());
        truck.setVehicleType(dto.getVehicleType());
        truck.setTotalCapacityKg(dto.getTotalCapacityKg());

        Truck saved = truckRepository.save(truck);
        return TruckDto.builder()
                .id(saved.getId())
                .registrationNumber(saved.getRegistrationNumber())
                .vehicleType(saved.getVehicleType())
                .totalCapacityKg(saved.getTotalCapacityKg())
                .build();
    }

    @Transactional
    public void deleteTruck(Long truckId) {
        if (!truckRepository.existsById(truckId)) {
            throw new IllegalArgumentException("Truck not found");
        }
        truckRepository.deleteById(truckId);
    }

    // --- TRIP MONITORING PANEL ---
    public List<TripDetailsDto> getAllTrips() {
        List<Route> routes = routeRepository.findAll();
        List<TripDetailsDto> detailsList = new ArrayList<>();

        for (Route route : routes) {
            // Map Route to RouteDto
            Truck truck = truckRepository.findById(route.getTruckId()).orElse(null);
            String regNum = truck != null ? truck.getRegistrationNumber() : "Unknown";
            
            String transporterEmail = "N/A";
            Long transporterId = null;
            if (truck != null) {
                User transporterUser = userRepository.findById(truck.getTransporterId()).orElse(null);
                if (transporterUser != null) {
                    transporterEmail = transporterUser.getEmail();
                    transporterId = transporterUser.getId();
                }
            }

            RouteDto routeDto = RouteDto.builder()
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

            // Map Truck to TruckDto
            TruckDto truckDto = truck != null ? TruckDto.builder()
                    .id(truck.getId())
                    .registrationNumber(truck.getRegistrationNumber())
                    .vehicleType(truck.getVehicleType())
                    .totalCapacityKg(truck.getTotalCapacityKg())
                    .build() : null;

            // Fetch Bookings on this Route
            List<Booking> bookings = bookingRepository.findByRouteId(route.getId());
            List<BookingDto> bookingDtos = bookings.stream().map(b -> {
                User customer = userRepository.findById(b.getCustomerId()).orElse(null);
                return BookingDto.builder()
                        .id(b.getId())
                        .customerId(b.getCustomerId())
                        .customerEmail(customer != null ? customer.getEmail() : "N/A")
                        .routeId(b.getRouteId())
                        .bookedCapacityKg(b.getBookedCapacityKg())
                        .status(b.getStatus())
                        .totalCost(b.getTotalCost())
                        .source(b.getSource())
                        .destination(b.getDestination())
                        .departureDate(route.getDepartureDate())
                        .cargoType(b.getCargoType())
                        .rejectionReason(b.getRejectionReason())
                        .build();
            }).collect(Collectors.toList());

            // Fetch All Tracking updates for this route's bookings
            List<TrackingUpdateDto> trackingUpdates = new ArrayList<>();
            for (Booking b : bookings) {
                List<TrackingUpdate> updates = trackingUpdateRepository.findByBookingIdOrderByTimestampDesc(b.getId());
                for (TrackingUpdate u : updates) {
                    trackingUpdates.add(new TrackingUpdateDto(
                            u.getId(),
                            u.getBookingId(),
                            u.getCurrentLocation(),
                            u.getStatusMessage(),
                            u.getTimestamp()
                    ));
                }
            }

            detailsList.add(new TripDetailsDto(routeDto, truckDto, bookingDtos, trackingUpdates, transporterEmail, transporterId));
        }

        return detailsList;
    }
}

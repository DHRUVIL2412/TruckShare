package com.truckshare.config;

import com.truckshare.entity.*;
import com.truckshare.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TransporterDocRepository docRepository;
    private final TruckRepository truckRepository;
    private final RouteRepository routeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      TransporterDocRepository docRepository,
                      TruckRepository truckRepository,
                      RouteRepository routeRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.docRepository = docRepository;
        this.truckRepository = truckRepository;
        this.routeRepository = routeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1. Seed Admin (if not present - handled here or in UserService, let's ensure it's seeded here)
        if (!userRepository.existsByEmail("admin@truckshare.com")) {
            User admin = User.builder()
                    .email("admin@truckshare.com")
                    .password(passwordEncoder.encode("adminpassword"))
                    .role(Role.ADMIN)
                    .verificationStatus(VerificationStatus.APPROVED)
                    .build();
            userRepository.save(admin);
        }

        // 2. Seed default approved Transporter
        if (!userRepository.existsByEmail("transporter@truckshare.com")) {
            User transporter = User.builder()
                    .email("transporter@truckshare.com")
                    .password(passwordEncoder.encode("transporterpassword"))
                    .role(Role.TRANSPORTER)
                    .verificationStatus(VerificationStatus.APPROVED)
                    .build();
            User savedTransporter = userRepository.save(transporter);

            // Transporter document
            TransporterDoc doc = TransporterDoc.builder()
                    .userId(savedTransporter.getId())
                    .licenseNumber("CDL-555-FED")
                    .verificationDocUrl("https://licensing.gov/docs/transporter_555.pdf")
                    .status(VerificationStatus.APPROVED)
                    .build();
            docRepository.save(doc);

            // Transporter Truck
            Truck truck = Truck.builder()
                    .transporterId(savedTransporter.getId())
                    .registrationNumber("CA-FLIGHT-101")
                    .vehicleType("Refrigerated Box")
                    .totalCapacityKg(12000.0)
                    .build();
            Truck savedTruck = truckRepository.save(truck);

            // Transporter Published Route
            java.util.List<RouteStop> stops = java.util.Arrays.asList(
                new RouteStop("Bakersfield", 180),
                new RouteStop("Fresno", 170),
                new RouteStop("San Francisco", 265)
            );

            Route route = Route.builder()
                    .truckId(savedTruck.getId())
                    .source("Los Angeles")
                    .destination("San Francisco")
                    .departureDate(LocalDate.now().plusDays(5))
                    .totalCapacityKg(12000.0)
                    .availableCapacityKg(12000.0)
                    .ratePerKm(1.50)
                    .stops(stops)
                    .distanceKm(615)
                    .build();
            routeRepository.save(route);
        }

        // 3. Seed pending Transporter for Admin dashboard testing
        if (!userRepository.existsByEmail("pending_transporter@truckshare.com")) {
            User transporter = User.builder()
                    .email("pending_transporter@truckshare.com")
                    .password(passwordEncoder.encode("pendingpassword"))
                    .role(Role.TRANSPORTER)
                    .verificationStatus(VerificationStatus.PENDING)
                    .build();
            User savedTransporter = userRepository.save(transporter);

            TransporterDoc doc = TransporterDoc.builder()
                    .userId(savedTransporter.getId())
                    .licenseNumber("CDL-888-PENDING")
                    .verificationDocUrl("https://licensing.gov/docs/transporter_pending.pdf")
                    .status(VerificationStatus.PENDING)
                    .build();
            docRepository.save(doc);
        }

        // 4. Seed default Customer
        if (!userRepository.existsByEmail("customer@truckshare.com")) {
            User customer = User.builder()
                    .email("customer@truckshare.com")
                    .password(passwordEncoder.encode("customerpassword"))
                    .role(Role.CUSTOMER)
                    .verificationStatus(VerificationStatus.APPROVED)
                    .build();
            userRepository.save(customer);
        }
    }
}

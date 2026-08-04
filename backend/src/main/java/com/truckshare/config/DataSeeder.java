package com.truckshare.config;

import com.truckshare.entity.Role;
import com.truckshare.entity.Route;
import com.truckshare.entity.RouteStop;
import com.truckshare.entity.TransporterDoc;
import com.truckshare.entity.Truck;
import com.truckshare.entity.User;
import com.truckshare.entity.VerificationStatus;
import com.truckshare.repository.RouteRepository;
import com.truckshare.repository.TransporterDocRepository;
import com.truckshare.repository.TruckRepository;
import com.truckshare.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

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
    public void run(String... args) {

        seedAdmin();
        seedApprovedTransporter();
        seedPendingTransporter();
        seedCustomer();
    }

    private void seedAdmin() {

        if (userRepository.existsByEmail("admin@cargolink.com")) {
            return;
        }

        User admin = User.builder()
                .email("admin@cargolink.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .verificationStatus(VerificationStatus.APPROVED)
                .build();

        userRepository.save(admin);
    }

    private void seedApprovedTransporter() {

        if (userRepository.existsByEmail("transporter@gmail.com")) {
            return;
        }

        User transporter = User.builder()
                .email("transporter@gmail.com")
                .password(passwordEncoder.encode("transporter123"))
                .role(Role.TRANSPORTER)
                .verificationStatus(VerificationStatus.APPROVED)
                .build();

        User savedTransporter = userRepository.save(transporter);

        TransporterDoc document = TransporterDoc.builder()
                .userId(savedTransporter.getId())
                .licenseNumber("GJ01TR2026")
                .verificationDocUrl("http://localhost:8080/files/verification-docs/transporter_license.pdf")
                .status(VerificationStatus.APPROVED)
                .build();

        docRepository.save(document);

        Truck truck = Truck.builder()
                .transporterId(savedTransporter.getId())
                .registrationNumber("GJ01AB1234")
                .vehicleType("Container Truck")
                .totalCapacityKg(15000.0)
                .build();

        Truck savedTruck = truckRepository.save(truck);

        List<RouteStop> stops = Arrays.asList(
                new RouteStop("Vadodara", 110),
                new RouteStop("Anand", 45),
                new RouteStop("Ahmedabad", 100)
        );

        Route route = Route.builder()
                .truckId(savedTruck.getId())
                .source("Surat")
                .destination("Ahmedabad")
                .departureDate(LocalDate.now().plusDays(3))
                .totalCapacityKg(15000.0)
                .availableCapacityKg(15000.0)
                .ratePerKm(18.50)
                .distanceKm(270)
                .stops(stops)
                .build();

        routeRepository.save(route);
    }

    private void seedPendingTransporter() {

        if (userRepository.existsByEmail("pendingtransporter@gmail.com")) {
            return;
        }

        User transporter = User.builder()
                .email("pendingtransporter@gmail.com")
                .password(passwordEncoder.encode("pending123"))
                .role(Role.TRANSPORTER)
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        User savedTransporter = userRepository.save(transporter);

        TransporterDoc document = TransporterDoc.builder()
                .userId(savedTransporter.getId())
                .licenseNumber("MH12TR9876")
                .verificationDocUrl("http://localhost:8080/files/verification-docs/pending_license.pdf")
                .status(VerificationStatus.PENDING)
                .build();

        docRepository.save(document);
    }

    private void seedCustomer() {

        if (userRepository.existsByEmail("customer@gmail.com")) {
            return;
        }

        User customer = User.builder()
                .email("customer@gmail.com")
                .password(passwordEncoder.encode("customer123"))
                .role(Role.CUSTOMER)
                .verificationStatus(VerificationStatus.APPROVED)
                .build();

        userRepository.save(customer);
    }
}
package com.truckshare.controller;

import com.truckshare.dto.BookingDto;
import com.truckshare.dto.RouteDto;
import com.truckshare.dto.TrackingUpdateDto;
import com.truckshare.dto.TruckDto;
import com.truckshare.entity.BookingStatus;
import com.truckshare.entity.User;
import com.truckshare.entity.VerificationStatus;
import com.truckshare.service.TransporterService;
import com.truckshare.service.UserService;
import com.truckshare.service.TrackingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/transporter")
@PreAuthorize("hasRole('TRANSPORTER')")
public class TransporterController {

    private final TransporterService transporterService;
    private final UserService userService;
    private final TrackingService trackingService;

    public TransporterController(TransporterService transporterService,
                                 UserService userService,
                                 TrackingService trackingService) {
        this.transporterService = transporterService;
        this.userService = userService;
        this.trackingService = trackingService;
    }

    private User getApprovedTransporter(Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        if (user.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new IllegalStateException("Transporter account is not approved yet.");
        }
        return user;
    }

    @PostMapping("/trucks")
    public ResponseEntity<?> addTruck(@RequestBody TruckDto dto, Principal principal) {
        try {
            User transporter = getApprovedTransporter(principal);
            TruckDto saved = transporterService.addTruck(dto, transporter.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/trucks")
    public ResponseEntity<?> getTrucks(Principal principal) {
        try {
            User transporter = getApprovedTransporter(principal);
            List<TruckDto> trucks = transporterService.getTrucks(transporter.getId());
            return ResponseEntity.ok(trucks);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @PostMapping("/routes")
    public ResponseEntity<?> publishRoute(@RequestBody RouteDto dto, Principal principal) {
        try {
            User transporter = getApprovedTransporter(principal);
            RouteDto saved = transporterService.publishRoute(dto, transporter.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/routes")
    public ResponseEntity<?> getRoutes(Principal principal) {
        try {
            User transporter = getApprovedTransporter(principal);
            List<RouteDto> routes = transporterService.getRoutes(transporter.getId());
            return ResponseEntity.ok(routes);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> getIncomingBookings(Principal principal) {
        try {
            User transporter = getApprovedTransporter(principal);
            List<BookingDto> bookings = transporterService.getIncomingBookings(transporter.getId());
            return ResponseEntity.ok(bookings);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @PutMapping("/bookings/{id}/status")
    public ResponseEntity<?> updateBookingStatus(
            @PathVariable("id") Long bookingId,
            @RequestParam("status") BookingStatus status,
            @RequestParam(value = "reason", required = false) String reason,
            Principal principal) {
        try {
            User transporter = getApprovedTransporter(principal);
            transporterService.updateBookingStatus(bookingId, status, reason, transporter.getId());
            return ResponseEntity.ok("Booking status updated to " + status);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/tracking")
    public ResponseEntity<?> addTrackingUpdate(@RequestBody TrackingUpdateDto dto, Principal principal) {
        try {
            getApprovedTransporter(principal);
            TrackingUpdateDto saved = trackingService.addTrackingUpdate(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

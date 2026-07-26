package com.truckshare.controller;

import com.truckshare.dto.TransporterVerificationDto;
import com.truckshare.dto.TruckDto;
import com.truckshare.entity.User;
import com.truckshare.entity.VerificationStatus;
import com.truckshare.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/transporters")
    public ResponseEntity<List<TransporterVerificationDto>> getTransporters() {
        return ResponseEntity.ok(adminService.getTransportersToVerify());
    }

    @PutMapping("/transporters/{id}/verify")
    public ResponseEntity<String> verifyTransporter(
            @PathVariable("id") Long userId,
            @RequestParam("status") VerificationStatus status) {
        try {
            adminService.verifyTransporter(userId, status);
            return ResponseEntity.ok("Transporter verification status updated to " + status);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // --- NEW ADMIN CAPABILITIES ---

    // 1. User Management
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable("id") Long userId, @RequestBody User updatedUser) {
        try {
            User saved = adminService.updateUser(userId, updatedUser);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/users/{id}/reset-password")
    public ResponseEntity<String> resetPassword(@PathVariable("id") Long userId, @RequestParam("password") String password) {
        try {
            adminService.resetPassword(userId, password);
            return ResponseEntity.ok("Password reset successful.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. Fleet Management
    @GetMapping("/trucks")
    public ResponseEntity<List<TruckDto>> getAllTrucks() {
        return ResponseEntity.ok(adminService.getAllTrucks());
    }

    @PutMapping("/trucks/{id}")
    public ResponseEntity<?> updateTruck(@PathVariable("id") Long truckId, @RequestBody TruckDto dto) {
        try {
            TruckDto saved = adminService.updateTruck(truckId, dto);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/trucks/{id}")
    public ResponseEntity<Void> deleteTruck(@PathVariable("id") Long truckId) {
        try {
            adminService.deleteTruck(truckId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/trips")
    public ResponseEntity<List<com.truckshare.dto.TripDetailsDto>> getAllTrips() {
        return ResponseEntity.ok(adminService.getAllTrips());
    }
}

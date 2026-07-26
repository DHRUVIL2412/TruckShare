package com.truckshare.controller;

import com.truckshare.dto.BookingDto;
import com.truckshare.dto.BookingRequest;
import com.truckshare.dto.RouteDto;
import com.truckshare.dto.TrackingUpdateDto;
import com.truckshare.entity.User;
import com.truckshare.service.CustomerService;
import com.truckshare.service.UserService;
import com.truckshare.service.TrackingService;
import com.truckshare.entity.CargoType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final CustomerService customerService;
    private final UserService userService;
    private final TrackingService trackingService;

    public CustomerController(CustomerService customerService,
                              UserService userService,
                              TrackingService trackingService) {
        this.customerService = customerService;
        this.userService = userService;
        this.trackingService = trackingService;
    }

    @GetMapping("/routes/search")
    public ResponseEntity<List<RouteDto>> searchRoutes(
            @RequestParam("source") String source,
            @RequestParam("destination") String destination,
            @RequestParam("capacity") Double capacity,
            @RequestParam(value = "cargoType", required = false) CargoType cargoType) {
        List<RouteDto> routes = customerService.searchRoutes(source, destination, capacity, cargoType);
        return ResponseEntity.ok(routes);
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> bookCargoSpace(@RequestBody BookingRequest request, Principal principal) {
        try {
            User customer = userService.getUserByEmail(principal.getName());
            BookingDto booking = customerService.bookCargoSpace(request, customer.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(booking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingDto>> getBookings(Principal principal) {
        User customer = userService.getUserByEmail(principal.getName());
        List<BookingDto> bookings = customerService.getBookings(customer.getId());
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/tracking/{bookingId}")
    public ResponseEntity<List<TrackingUpdateDto>> getTrackingUpdates(@PathVariable("bookingId") Long bookingId) {
        List<TrackingUpdateDto> updates = trackingService.getTrackingUpdates(bookingId);
        return ResponseEntity.ok(updates);
    }
}

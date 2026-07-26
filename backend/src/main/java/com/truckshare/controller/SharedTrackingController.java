package com.truckshare.controller;

import com.truckshare.dto.TrackingUpdateDto;
import com.truckshare.service.TrackingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/shared/tracking")
public class SharedTrackingController {

    private final TrackingService trackingService;

    public SharedTrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<List<TrackingUpdateDto>> getTrackingUpdates(@PathVariable("bookingId") Long bookingId) {
        List<TrackingUpdateDto> updates = trackingService.getTrackingUpdates(bookingId);
        return ResponseEntity.ok(updates);
    }
}

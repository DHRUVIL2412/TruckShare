package com.truckshare.service;

import com.truckshare.config.UpdateHandler;
import com.truckshare.dto.TrackingUpdateDto;
import com.truckshare.entity.*;
import com.truckshare.repository.BookingRepository;
import com.truckshare.repository.RouteRepository;
import com.truckshare.repository.TrackingUpdateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrackingService {

    private final TrackingUpdateRepository trackingUpdateRepository;
    private final BookingRepository bookingRepository;
    private final RouteRepository routeRepository;

    public TrackingService(TrackingUpdateRepository trackingUpdateRepository,
                           BookingRepository bookingRepository,
                           RouteRepository routeRepository) {
        this.trackingUpdateRepository = trackingUpdateRepository;
        this.bookingRepository = bookingRepository;
        this.routeRepository = routeRepository;
    }

    @Transactional
    public TrackingUpdateDto addTrackingUpdate(TrackingUpdateDto dto) {
        Booking booking = bookingRepository.findById(dto.getBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        Route route = routeRepository.findById(booking.getRouteId())
                .orElseThrow(() -> new IllegalArgumentException("Route not found"));

        // Build sequential stop locations list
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

        // Build cumulative distances list
        List<Integer> cumulativeDistances = new ArrayList<>();
        cumulativeDistances.add(0);
        int currentCumulative = 0;
        if (route.getStops() != null) {
            for (RouteStop stop : route.getStops()) {
                currentCumulative += stop.getDistanceFromPreviousKm() != null ? stop.getDistanceFromPreviousKm() : 0;
                cumulativeDistances.add(currentCumulative);
            }
        }

        if (cumulativeDistances.size() < locations.size()) {
            int diff = locations.size() - cumulativeDistances.size();
            for (int i = 0; i < diff; i++) {
                currentCumulative += route.getDistanceKm() != null ? route.getDistanceKm() : 1;
                cumulativeDistances.add(currentCumulative);
            }
        }

        // Locate indices
        String currentLocStr = dto.getCurrentLocation().trim().toLowerCase();
        int currentIndex = locations.indexOf(currentLocStr);
        int pickUpIndex = locations.indexOf(booking.getSource().trim().toLowerCase());
        int dropOffIndex = locations.indexOf(booking.getDestination().trim().toLowerCase());

        // Calculate dynamic remaining distance to the booked destination
        int remainingDistance = 0;
        if (currentIndex != -1 && dropOffIndex != -1 && dropOffIndex > currentIndex) {
            remainingDistance = cumulativeDistances.get(dropOffIndex) - cumulativeDistances.get(currentIndex);
        }

        // Anomaly skip checks
        List<TrackingUpdate> pastUpdates = trackingUpdateRepository.findByBookingIdOrderByTimestampDesc(booking.getId());
        int lastIndex = pickUpIndex;
        if (!pastUpdates.isEmpty()) {
            String lastLocStr = pastUpdates.get(0).getCurrentLocation().trim().toLowerCase();
            int foundIdx = locations.indexOf(lastLocStr);
            if (foundIdx != -1) {
                lastIndex = foundIdx;
            }
        }

        boolean anomaly = false;
        if (currentIndex != -1 && currentIndex > lastIndex + 1) {
            anomaly = true;
        }

        // Auto transition status state machine
        String msgLower = dto.getStatusMessage().toLowerCase();
        boolean containsArrival = msgLower.contains("reached") || msgLower.contains("delivered");

        if (currentIndex != -1 && currentIndex == dropOffIndex && containsArrival) {
            booking.setStatus(BookingStatus.COMPLETED);
        } else if (currentIndex != -1 && currentIndex == dropOffIndex) {
            booking.setStatus(BookingStatus.IN_TRANSIT);
        } else if (currentIndex != -1 && currentIndex == pickUpIndex) {
            booking.setStatus(BookingStatus.ACCEPTED);
        } else if (currentIndex != -1 && currentIndex > pickUpIndex && currentIndex < dropOffIndex) {
            booking.setStatus(BookingStatus.REACHED_STOP);
        } else {
            booking.setStatus(BookingStatus.IN_TRANSIT);
        }

        bookingRepository.save(booking);

        // Prepend anomaly indicator if flagged
        String finalMsg = dto.getStatusMessage();
        if (anomaly) {
            finalMsg = "[ANOMALY: Skipped Stops] " + finalMsg;
        }

        TrackingUpdate update = TrackingUpdate.builder()
                .bookingId(dto.getBookingId())
                .currentLocation(dto.getCurrentLocation())
                .statusMessage(finalMsg)
                .timestamp(LocalDateTime.now())
                .remainingDistanceKm(remainingDistance)
                .anomaly(anomaly)
                .build();

        TrackingUpdate saved = trackingUpdateRepository.save(update);

        // Notify subscribers in real-time
        UpdateHandler.broadcast("update");

        return mapToDto(saved);
    }

    public List<TrackingUpdateDto> getTrackingUpdates(Long bookingId) {
        return trackingUpdateRepository.findByBookingIdOrderByTimestampDesc(bookingId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private TrackingUpdateDto mapToDto(TrackingUpdate update) {
        return TrackingUpdateDto.builder()
                .id(update.getId())
                .bookingId(update.getBookingId())
                .currentLocation(update.getCurrentLocation())
                .statusMessage(update.getStatusMessage())
                .timestamp(update.getTimestamp())
                .remainingDistanceKm(update.getRemainingDistanceKm())
                .anomaly(update.getAnomaly())
                .build();
    }
}

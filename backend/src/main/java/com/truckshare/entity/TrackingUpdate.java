package com.truckshare.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tracking_updates")
public class TrackingUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "current_location", nullable = false)
    private String currentLocation;

    @Column(name = "status_message", nullable = false)
    private String statusMessage;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "remaining_distance_km")
    private Integer remainingDistanceKm;

    @Column(name = "anomaly")
    private Boolean anomaly;

    public TrackingUpdate() {}

    public TrackingUpdate(Long id, Long bookingId, String currentLocation, String statusMessage, LocalDateTime timestamp, Integer remainingDistanceKm, Boolean anomaly) {
        this.id = id;
        this.bookingId = bookingId;
        this.currentLocation = currentLocation;
        this.statusMessage = statusMessage;
        this.timestamp = timestamp;
        this.remainingDistanceKm = remainingDistanceKm;
        this.anomaly = anomaly;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getRemainingDistanceKm() {
        return remainingDistanceKm;
    }

    public void setRemainingDistanceKm(Integer remainingDistanceKm) {
        this.remainingDistanceKm = remainingDistanceKm;
    }

    public Boolean getAnomaly() {
        return anomaly;
    }

    public void setAnomaly(Boolean anomaly) {
        this.anomaly = anomaly;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long bookingId;
        private String currentLocation;
        private String statusMessage;
        private LocalDateTime timestamp;
        private Integer remainingDistanceKm;
        private Boolean anomaly;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder bookingId(Long bookingId) {
            this.bookingId = bookingId;
            return this;
        }

        public Builder currentLocation(String currentLocation) {
            this.currentLocation = currentLocation;
            return this;
        }

        public Builder statusMessage(String statusMessage) {
            this.statusMessage = statusMessage;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder remainingDistanceKm(Integer remainingDistanceKm) {
            this.remainingDistanceKm = remainingDistanceKm;
            return this;
        }

        public Builder anomaly(Boolean anomaly) {
            this.anomaly = anomaly;
            return this;
        }

        public TrackingUpdate build() {
            return new TrackingUpdate(id, bookingId, currentLocation, statusMessage, timestamp, remainingDistanceKm, anomaly);
        }
    }
}

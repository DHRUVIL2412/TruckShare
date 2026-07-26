package com.truckshare.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "truck_id", nullable = false)
    private Long truckId;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String destination;

    @Column(name = "departure_date", nullable = false)
    private LocalDate departureDate;

    @Column(name = "total_capacity_kg", nullable = false)
    private Double totalCapacityKg;

    @Column(name = "available_capacity_kg", nullable = false)
    private Double availableCapacityKg;

    @Column(name = "rate_per_km", nullable = false)
    private Double ratePerKm;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "route_stops", joinColumns = @JoinColumn(name = "route_id"))
    private List<RouteStop> stops = new ArrayList<>();

    @Column(name = "distance_km", nullable = false)
    private Integer distanceKm;

    @Version
    private Integer version;

    public Route() {}

    public Route(Long id, Long truckId, String source, String destination, LocalDate departureDate, 
                 Double totalCapacityKg, Double availableCapacityKg, Double ratePerKm, List<RouteStop> stops, Integer distanceKm) {
        this.id = id;
        this.truckId = truckId;
        this.source = source;
        this.destination = destination;
        this.departureDate = departureDate;
        this.totalCapacityKg = totalCapacityKg;
        this.availableCapacityKg = availableCapacityKg;
        this.ratePerKm = ratePerKm;
        this.stops = stops != null ? stops : new ArrayList<>();
        this.distanceKm = distanceKm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTruckId() {
        return truckId;
    }

    public void setTruckId(Long truckId) {
        this.truckId = truckId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }

    public Double getTotalCapacityKg() {
        return totalCapacityKg;
    }

    public void setTotalCapacityKg(Double totalCapacityKg) {
        this.totalCapacityKg = totalCapacityKg;
    }

    public Double getAvailableCapacityKg() {
        return availableCapacityKg;
    }

    public void setAvailableCapacityKg(Double availableCapacityKg) {
        this.availableCapacityKg = availableCapacityKg;
    }

    public Double getRatePerKm() {
        return ratePerKm;
    }

    public void setRatePerKm(Double ratePerKm) {
        this.ratePerKm = ratePerKm;
    }

    public List<RouteStop> getStops() {
        return stops;
    }

    public void setStops(List<RouteStop> stops) {
        this.stops = stops;
    }

    public Integer getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Integer distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long truckId;
        private String source;
        private String destination;
        private LocalDate departureDate;
        private Double totalCapacityKg;
        private Double availableCapacityKg;
        private Double ratePerKm;
        private List<RouteStop> stops = new ArrayList<>();
        private Integer distanceKm;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder truckId(Long truckId) {
            this.truckId = truckId;
            return this;
        }

        public Builder source(String source) {
            this.source = source;
            return this;
        }

        public Builder destination(String destination) {
            this.destination = destination;
            return this;
        }

        public Builder departureDate(LocalDate departureDate) {
            this.departureDate = departureDate;
            return this;
        }

        public Builder totalCapacityKg(Double totalCapacityKg) {
            this.totalCapacityKg = totalCapacityKg;
            return this;
        }

        public Builder availableCapacityKg(Double availableCapacityKg) {
            this.availableCapacityKg = availableCapacityKg;
            return this;
        }

        public Builder ratePerKm(Double ratePerKm) {
            this.ratePerKm = ratePerKm;
            return this;
        }

        public Builder stops(List<RouteStop> stops) {
            this.stops = stops;
            return this;
        }

        public Builder distanceKm(Integer distanceKm) {
            this.distanceKm = distanceKm;
            return this;
        }

        public Route build() {
            return new Route(id, truckId, source, destination, departureDate, totalCapacityKg, 
                             availableCapacityKg, ratePerKm, stops, distanceKm);
        }
    }
}

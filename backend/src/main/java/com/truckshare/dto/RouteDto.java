package com.truckshare.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RouteDto {
    private Long id;
    private Long truckId;
    private String truckRegistrationNumber;
    private String source;
    private String destination;
    private LocalDate departureDate;
    private Double totalCapacityKg;
    private Double availableCapacityKg;
    private Double ratePerKm;
    private List<RouteStopDto> stops = new ArrayList<>();
    private Integer distanceKm;

    public RouteDto() {}

    public RouteDto(Long id, Long truckId, String truckRegistrationNumber, String source, String destination, 
                    LocalDate departureDate, Double totalCapacityKg, Double availableCapacityKg,
                    Double ratePerKm, List<RouteStopDto> stops, Integer distanceKm) {
        this.id = id;
        this.truckId = truckId;
        this.truckRegistrationNumber = truckRegistrationNumber;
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

    public String getTruckRegistrationNumber() {
        return truckRegistrationNumber;
    }

    public void setTruckRegistrationNumber(String truckRegistrationNumber) {
        this.truckRegistrationNumber = truckRegistrationNumber;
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

    public List<RouteStopDto> getStops() {
        return stops;
    }

    public void setStops(List<RouteStopDto> stops) {
        this.stops = stops;
    }

    public Integer getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Integer distanceKm) {
        this.distanceKm = distanceKm;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long truckId;
        private String truckRegistrationNumber;
        private String source;
        private String destination;
        private LocalDate departureDate;
        private Double totalCapacityKg;
        private Double availableCapacityKg;
        private Double ratePerKm;
        private List<RouteStopDto> stops = new ArrayList<>();
        private Integer distanceKm;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder truckId(Long truckId) {
            this.truckId = truckId;
            return this;
        }

        public Builder truckRegistrationNumber(String truckRegistrationNumber) {
            this.truckRegistrationNumber = truckRegistrationNumber;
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

        public Builder stops(List<RouteStopDto> stops) {
            this.stops = stops;
            return this;
        }

        public Builder distanceKm(Integer distanceKm) {
            this.distanceKm = distanceKm;
            return this;
        }

        public RouteDto build() {
            return new RouteDto(id, truckId, truckRegistrationNumber, source, destination, 
                                departureDate, totalCapacityKg, availableCapacityKg, ratePerKm, stops, distanceKm);
        }
    }
}

package com.truckshare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "route_id", nullable = false)
    private Long routeId;

    @Column(name = "booked_capacity_kg", nullable = false)
    private Double bookedCapacityKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column(name = "total_cost", nullable = false)
    private Double totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "cargo_type", nullable = false)
    private CargoType cargoType;

    @Column(name = "rejection_reason", nullable = true)
    private String rejectionReason;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String destination;

    @Version
    private Integer version;

    public Booking() {}

    public Booking(Long id, Long customerId, Long routeId, Double bookedCapacityKg, 
                   BookingStatus status, Double totalCost, CargoType cargoType, String rejectionReason,
                   String source, String destination) {
        this.id = id;
        this.customerId = customerId;
        this.routeId = routeId;
        this.bookedCapacityKg = bookedCapacityKg;
        this.status = status;
        this.totalCost = totalCost;
        this.cargoType = cargoType;
        this.rejectionReason = rejectionReason;
        this.source = source;
        this.destination = destination;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRouteId() {
        return routeId;
    }

    public void setRouteId(Long routeId) {
        this.routeId = routeId;
    }

    public Double getBookedCapacityKg() {
        return bookedCapacityKg;
    }

    public void setBookedCapacityKg(Double bookedCapacityKg) {
        this.bookedCapacityKg = bookedCapacityKg;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public CargoType getCargoType() {
        return cargoType;
    }

    public void setCargoType(CargoType cargoType) {
        this.cargoType = cargoType;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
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
        private Long customerId;
        private Long routeId;
        private Double bookedCapacityKg;
        private BookingStatus status;
        private Double totalCost;
        private CargoType cargoType;
        private String rejectionReason;
        private String source;
        private String destination;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder customerId(Long customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder routeId(Long routeId) {
            this.routeId = routeId;
            return this;
        }

        public Builder bookedCapacityKg(Double bookedCapacityKg) {
            this.bookedCapacityKg = bookedCapacityKg;
            return this;
        }

        public Builder status(BookingStatus status) {
            this.status = status;
            return this;
        }

        public Builder totalCost(Double totalCost) {
            this.totalCost = totalCost;
            return this;
        }

        public Builder cargoType(CargoType cargoType) {
            this.cargoType = cargoType;
            return this;
        }

        public Builder rejectionReason(String rejectionReason) {
            this.rejectionReason = rejectionReason;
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

        public Booking build() {
            return new Booking(id, customerId, routeId, bookedCapacityKg, status, totalCost, cargoType, rejectionReason, source, destination);
        }
    }
}

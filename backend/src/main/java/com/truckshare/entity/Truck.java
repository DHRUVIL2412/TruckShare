package com.truckshare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "trucks")
public class Truck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transporter_id", nullable = false)
    private Long transporterId;

    @Column(name = "registration_number", nullable = false, unique = true)
    private String registrationNumber;

    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @Column(name = "total_capacity_kg", nullable = false)
    private Double totalCapacityKg;

    public Truck() {}

    public Truck(Long id, Long transporterId, String registrationNumber, String vehicleType, Double totalCapacityKg) {
        this.id = id;
        this.transporterId = transporterId;
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.totalCapacityKg = totalCapacityKg;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTransporterId() {
        return transporterId;
    }

    public void setTransporterId(Long transporterId) {
        this.transporterId = transporterId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Double getTotalCapacityKg() {
        return totalCapacityKg;
    }

    public void setTotalCapacityKg(Double totalCapacityKg) {
        this.totalCapacityKg = totalCapacityKg;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long transporterId;
        private String registrationNumber;
        private String vehicleType;
        private Double totalCapacityKg;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder transporterId(Long transporterId) {
            this.transporterId = transporterId;
            return this;
        }

        public Builder registrationNumber(String registrationNumber) {
            this.registrationNumber = registrationNumber;
            return this;
        }

        public Builder vehicleType(String vehicleType) {
            this.vehicleType = vehicleType;
            return this;
        }

        public Builder totalCapacityKg(Double totalCapacityKg) {
            this.totalCapacityKg = totalCapacityKg;
            return this;
        }

        public Truck build() {
            return new Truck(id, transporterId, registrationNumber, vehicleType, totalCapacityKg);
        }
    }
}

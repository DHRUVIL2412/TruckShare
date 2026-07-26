package com.truckshare.dto;

public class TruckDto {
    private Long id;
    private String registrationNumber;
    private String vehicleType;
    private Double totalCapacityKg;

    public TruckDto() {}

    public TruckDto(Long id, String registrationNumber, String vehicleType, Double totalCapacityKg) {
        this.id = id;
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
        private String registrationNumber;
        private String vehicleType;
        private Double totalCapacityKg;

        public Builder id(Long id) {
            this.id = id;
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

        public TruckDto build() {
            return new TruckDto(id, registrationNumber, vehicleType, totalCapacityKg);
        }
    }
}

package com.truckshare.dto;

import com.truckshare.entity.BookingStatus;
import com.truckshare.entity.CargoType;
import java.time.LocalDate;

public class BookingDto {
    private Long id;
    private Long customerId;
    private String customerEmail;
    private Long routeId;
    private Double bookedCapacityKg;
    private BookingStatus status;
    private Double totalCost;
    private String source;
    private String destination;
    private LocalDate departureDate;
    private CargoType cargoType;
    private String rejectionReason;

    public BookingDto() {}

    public BookingDto(Long id, Long customerId, String customerEmail, Long routeId, Double bookedCapacityKg, 
                      BookingStatus status, Double totalCost, String source, String destination, LocalDate departureDate,
                      CargoType cargoType, String rejectionReason) {
        this.id = id;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.routeId = routeId;
        this.bookedCapacityKg = bookedCapacityKg;
        this.status = status;
        this.totalCost = totalCost;
        this.source = source;
        this.destination = destination;
        this.departureDate = departureDate;
        this.cargoType = cargoType;
        this.rejectionReason = rejectionReason;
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

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long customerId;
        private String customerEmail;
        private Long routeId;
        private Double bookedCapacityKg;
        private BookingStatus status;
        private Double totalCost;
        private String source;
        private String destination;
        private LocalDate departureDate;
        private CargoType cargoType;
        private String rejectionReason;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder customerId(Long customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder customerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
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

        public Builder cargoType(CargoType cargoType) {
            this.cargoType = cargoType;
            return this;
        }

        public Builder rejectionReason(String rejectionReason) {
            this.rejectionReason = rejectionReason;
            return this;
        }

        public BookingDto build() {
            return new BookingDto(id, customerId, customerEmail, routeId, bookedCapacityKg, 
                                  status, totalCost, source, destination, departureDate, cargoType, rejectionReason);
        }
    }
}

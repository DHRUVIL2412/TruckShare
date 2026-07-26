package com.truckshare.dto;

import com.truckshare.entity.CargoType;

public class BookingRequest {
    private Long routeId;
    private Double bookedCapacityKg;
    private CargoType cargoType;
    private String source;
    private String destination;

    public BookingRequest() {}

    public BookingRequest(Long routeId, Double bookedCapacityKg, CargoType cargoType, String source, String destination) {
        this.routeId = routeId;
        this.bookedCapacityKg = bookedCapacityKg;
        this.cargoType = cargoType;
        this.source = source;
        this.destination = destination;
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

    public CargoType getCargoType() {
        return cargoType;
    }

    public void setCargoType(CargoType cargoType) {
        this.cargoType = cargoType;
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
}

package com.truckshare.dto;

import java.util.List;

public class TripDetailsDto {
    private RouteDto route;
    private TruckDto truck;
    private List<BookingDto> bookings;
    private List<TrackingUpdateDto> trackingUpdates;
    private String transporterEmail;
    private Long transporterId;

    public TripDetailsDto() {}

    public TripDetailsDto(RouteDto route, TruckDto truck, List<BookingDto> bookings, List<TrackingUpdateDto> trackingUpdates) {
        this.route = route;
        this.truck = truck;
        this.bookings = bookings;
        this.trackingUpdates = trackingUpdates;
    }

    public TripDetailsDto(RouteDto route, TruckDto truck, List<BookingDto> bookings, List<TrackingUpdateDto> trackingUpdates, String transporterEmail, Long transporterId) {
        this.route = route;
        this.truck = truck;
        this.bookings = bookings;
        this.trackingUpdates = trackingUpdates;
        this.transporterEmail = transporterEmail;
        this.transporterId = transporterId;
    }

    public RouteDto getRoute() {
        return route;
    }

    public void setRoute(RouteDto route) {
        this.route = route;
    }

    public TruckDto getTruck() {
        return truck;
    }

    public void setTruck(TruckDto truck) {
        this.truck = truck;
    }

    public List<BookingDto> getBookings() {
        return bookings;
    }

    public void setBookings(List<BookingDto> bookings) {
        this.bookings = bookings;
    }

    public List<TrackingUpdateDto> getTrackingUpdates() {
        return trackingUpdates;
    }

    public void setTrackingUpdates(List<TrackingUpdateDto> trackingUpdates) {
        this.trackingUpdates = trackingUpdates;
    }

    public String getTransporterEmail() {
        return transporterEmail;
    }

    public void setTransporterEmail(String transporterEmail) {
        this.transporterEmail = transporterEmail;
    }

    public Long getTransporterId() {
        return transporterId;
    }

    public void setTransporterId(Long transporterId) {
        this.transporterId = transporterId;
    }
}

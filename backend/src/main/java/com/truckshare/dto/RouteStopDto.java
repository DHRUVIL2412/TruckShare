package com.truckshare.dto;

public class RouteStopDto {
    private String location;
    private Integer distanceFromPreviousKm;

    public RouteStopDto() {}

    public RouteStopDto(String location, Integer distanceFromPreviousKm) {
        this.location = location;
        this.distanceFromPreviousKm = distanceFromPreviousKm;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getDistanceFromPreviousKm() {
        return distanceFromPreviousKm;
    }

    public void setDistanceFromPreviousKm(Integer distanceFromPreviousKm) {
        this.distanceFromPreviousKm = distanceFromPreviousKm;
    }
}

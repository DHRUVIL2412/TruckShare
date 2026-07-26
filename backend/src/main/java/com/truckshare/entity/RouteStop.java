package com.truckshare.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class RouteStop {
    private String location;
    private Integer distanceFromPreviousKm;

    public RouteStop() {}

    public RouteStop(String location, Integer distanceFromPreviousKm) {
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

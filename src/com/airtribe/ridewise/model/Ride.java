package com.airtribe.ridewise.model;

public class Ride {

    private final String id;
    private final Rider rider;
    private Driver driver;
    private double distance;
    private RideStatus status;
    private FareReceipt fareReceipt;

    public Ride(String id, Rider rider) {
        this.id = id;
        this.rider = rider;
        this.status = RideStatus.REQUESTED;
    }

    public String getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public FareReceipt getFareReceipt() {
        return fareReceipt;
    }

    public void setFareReceipt(FareReceipt fareReceipt) {
        this.fareReceipt = fareReceipt;
    }

    @Override
    public String toString() {
        String driverName = driver != null ? driver.getName() : "unassigned";
        String fareInfo = fareReceipt != null ? ", fare=" + fareReceipt.getAmount() : "";
        return "Ride{id='" + id + "', rider='" + rider.getName() + "', driver='" + driverName
                + "', distance=" + distance + ", status=" + status + fareInfo + "}";
    }
}

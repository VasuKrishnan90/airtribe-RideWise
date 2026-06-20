package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RideService {

    private final DriverService driverService;
    private final RideMatchingStrategy matchingStrategy;
    private final FareStrategy fareStrategy;
    private final Map<String, Ride> rides = new HashMap<>();

    public RideService(
            DriverService driverService,
            RideMatchingStrategy matchingStrategy,
            FareStrategy fareStrategy) {
        this.driverService = driverService;
        this.matchingStrategy = matchingStrategy;
        this.fareStrategy = fareStrategy;
    }

    public Ride requestRide(Rider rider) {
        List<Driver> availableDrivers = driverService.listAvailableDrivers();
        if (availableDrivers.isEmpty()) {
            throw new NoDriverAvailableException("No drivers are currently available.");
        }

        Ride ride = new Ride(IdGenerator.generateId(), rider);
        rides.put(ride.getId(), ride);

        Driver matchedDriver = matchingStrategy.findDriver(rider, availableDrivers);
        if (matchedDriver == null) {
            ride.setStatus(RideStatus.CANCELLED);
            throw new NoDriverAvailableException("Could not match a driver for this ride.");
        }

        assignDriver(ride, matchedDriver);
        return ride;
    }

    private void assignDriver(Ride ride, Driver driver) {
        double distance = ride.getRider().getLocation().distanceTo(driver.getCurrentLocation());
        ride.setDriver(driver);
        ride.setDistance(distance);
        ride.setStatus(RideStatus.ASSIGNED);
        driverService.updateAvailability(driver.getId(), false);
    }

    public FareReceipt completeRide(String rideId) {
        Ride ride = rides.get(rideId);
        if (ride == null) {
            throw new IllegalArgumentException("Ride not found: " + rideId);
        }
        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new IllegalStateException("Only assigned rides can be completed. Current status: " + ride.getStatus());
        }

        double amount = fareStrategy.calculateFare(ride);
        FareReceipt receipt = new FareReceipt(rideId, amount, LocalDateTime.now());
        ride.setFareReceipt(receipt);
        ride.setStatus(RideStatus.COMPLETED);

        Driver driver = ride.getDriver();
        driverService.updateAvailability(driver.getId(), true);
        driver.incrementCompletedRideCount();

        return receipt;
    }

    public Optional<Ride> getRideById(String rideId) {
        return Optional.ofNullable(rides.get(rideId));
    }

    public List<Ride> getAllRides() {
        return new ArrayList<>(rides.values());
    }
}

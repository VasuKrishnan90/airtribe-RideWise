package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

public class DefaultFareStrategy implements FareStrategy {

    private static final double BASE_RATE = 10.0;

    @Override
    public double calculateFare(Ride ride) {
        return BASE_RATE * ride.getDistance();
    }
}

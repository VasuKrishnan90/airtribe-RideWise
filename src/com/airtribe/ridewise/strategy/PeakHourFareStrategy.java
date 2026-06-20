package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

import java.time.LocalTime;

public class PeakHourFareStrategy implements FareStrategy {

    private static final double PEAK_MULTIPLIER = 1.5;
    private static final LocalTime PEAK_START = LocalTime.of(8, 0);
    private static final LocalTime PEAK_END = LocalTime.of(10, 0);

    private final FareStrategy baseStrategy;

    public PeakHourFareStrategy() {
        this(new DefaultFareStrategy());
    }

    PeakHourFareStrategy(FareStrategy baseStrategy) {
        this.baseStrategy = baseStrategy;
    }

    @Override
    public double calculateFare(Ride ride) {
        double fare = baseStrategy.calculateFare(ride);
        if (isPeakHour()) {
            fare *= PEAK_MULTIPLIER;
        }
        return fare;
    }

    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        return !now.isBefore(PEAK_START) && now.isBefore(PEAK_END);
    }
}

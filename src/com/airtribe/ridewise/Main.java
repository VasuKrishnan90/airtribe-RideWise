package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private final Scanner scanner;
    private final RiderService riderService;
    private final DriverService driverService;
    private final RideService rideService;

    public Main(RiderService riderService, DriverService driverService, RideService rideService) {
        this.scanner = new Scanner(System.in);
        this.riderService = riderService;
        this.driverService = driverService;
        this.rideService = rideService;
    }

    public static void main(String[] args) {
        RiderService riderService = new RiderService();
        DriverService driverService = new DriverService();

        RideMatchingStrategy matchingStrategy = new NearestDriverStrategy();
        FareStrategy fareStrategy = new DefaultFareStrategy();
        RideService rideService = new RideService(driverService, matchingStrategy, fareStrategy);

        Main app = new Main(riderService, driverService, rideService);
        app.run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> addRider();
                case 2 -> addDriver();
                case 3 -> viewAvailableDrivers();
                case 4 -> requestRide();
                case 5 -> completeRide();
                case 6 -> viewRides();
                case 7 -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please select 1-7.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("=== RideWise ===");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride");
        System.out.println("5. Complete Ride");
        System.out.println("6. View Rides");
        System.out.println("7. Exit");
    }

    private void addRider() {
        try {
            String name = readLine("Enter rider name: ");
            double x = readDouble("Enter location X: ");
            double y = readDouble("Enter location Y: ");
            Rider rider = riderService.registerRider(name, x, y);
            System.out.println("Rider registered: " + rider);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addDriver() {
        try {
            String name = readLine("Enter driver name: ");
            double x = readDouble("Enter location X: ");
            double y = readDouble("Enter location Y: ");
            VehicleType vehicleType = readVehicleType();
            Driver driver = driverService.registerDriver(name, x, y, vehicleType);
            System.out.println("Driver registered: " + driver);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAvailableDrivers() {
        List<Driver> drivers = driverService.listAvailableDrivers();
        if (drivers.isEmpty()) {
            System.out.println("No available drivers.");
            return;
        }
        System.out.println("Available drivers:");
        for (Driver driver : drivers) {
            System.out.println("  " + driver);
        }
    }

    private void requestRide() {
        try {
            String riderId = readLine("Enter rider ID: ");
            Optional<Rider> rider = riderService.getRiderById(riderId);
            if (rider.isEmpty()) {
                System.out.println("Rider not found.");
                return;
            }
            Ride ride = rideService.requestRide(rider.get());
            System.out.println("Ride assigned: " + ride);
        } catch (NoDriverAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void completeRide() {
        try {
            String rideId = readLine("Enter ride ID: ");
            FareReceipt receipt = rideService.completeRide(rideId);
            System.out.println("Ride completed. " + receipt);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewRides() {
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            System.out.println("No rides found.");
            return;
        }
        System.out.println("All rides:");
        for (Ride ride : rides) {
            System.out.println("  " + ride);
        }
    }

    private VehicleType readVehicleType() {
        System.out.println("Vehicle types: 1=BIKE, 2=AUTO, 3=CAR");
        int choice = readInt("Select vehicle type: ");
        return switch (choice) {
            case 1 -> VehicleType.BIKE;
            case 2 -> VehicleType.AUTO;
            case 3 -> VehicleType.CAR;
            default -> throw new IllegalArgumentException("Invalid vehicle type. Choose 1, 2, or 3.");
        };
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be empty.");
        }
        return line;
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextInt()) {
            scanner.nextLine();
            throw new IllegalArgumentException("Invalid number.");
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextDouble()) {
            scanner.nextLine();
            throw new IllegalArgumentException("Invalid number.");
        }
        double value = scanner.nextDouble();
        scanner.nextLine();
        return value;
    }
}

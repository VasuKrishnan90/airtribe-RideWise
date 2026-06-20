# RideWise

A simplified, console-based ride-sharing system (Uber/Ola style) built to demonstrate low-level design (LLD) and object-oriented design principles.

The goal is not a production app — it is a reference implementation showing **Strategy Pattern**, **SOLID**, **composition over inheritance**, and **low coupling** between layers.

## Features

- Register riders and drivers
- View available drivers
- Request rides with pluggable driver-matching strategies
- Calculate fares with pluggable pricing strategies
- Track ride lifecycle: `REQUESTED` → `ASSIGNED` → `COMPLETED` | `CANCELLED`

## Requirements

- Java 21+
- No external dependencies

## Run

**IntelliJ IDEA:** Open the project and run `com.airtribe.ridewise.Main`.

**Command line:**

```bash
mkdir -p out
find src -name "*.java" | xargs javac -d out
java -cp out com.airtribe.ridewise.Main
```

## Console Menu

| Option | Action                 |
| ------ | ---------------------- |
| 1      | Add Rider              |
| 2      | Add Driver             |
| 3      | View Available Drivers |
| 4      | Request Ride           |
| 5      | Complete Ride          |
| 6      | View Rides             |
| 7      | Exit                   |

### Quick start

1. Add a driver (option 2) — note the generated driver ID.
2. Add a rider (option 1) — note the generated rider ID.
3. Request a ride (option 4) — enter the rider ID.
4. Complete the ride (option 5) — enter the ride ID; a fare receipt is generated.

## Architecture

```
Main (console)
  ├── RiderService
  ├── DriverService
  └── RideService
        ├── RideMatchingStrategy  → NearestDriverStrategy | LeastActiveDriverStrategy
        └── FareStrategy          → DefaultFareStrategy   | PeakHourFareStrategy
```

Strategies are injected into `RideService` via constructor — services depend on interfaces, not concrete implementations (DIP).

## Project Structure

```
src/com/airtribe/ridewise/
├── Main.java
├── model/          # Rider, Driver, Ride, FareReceipt, RideStatus, VehicleType, Location
├── strategy/       # RideMatchingStrategy, FareStrategy + implementations
├── service/        # RiderService, DriverService, RideService
├── exception/      # NoDriverAvailableException
└── util/           # IdGenerator
```

## Design Highlights

| Principle | Application                                                        |
| --------- | ------------------------------------------------------------------ |
| **SRP**   | Each service and strategy class has a single responsibility        |
| **OCP**   | Add new matching or pricing by creating a new strategy class       |
| **LSP**   | Strategy implementations are interchangeable via their interfaces  |
| **ISP**   | Small, focused interfaces: `RideMatchingStrategy`, `FareStrategy`  |
| **DIP**   | `RideService` receives strategy interfaces through its constructor |

### Swapping strategies

Change the wiring in `Main.main()` — no changes to `RideService`:

```java
RideMatchingStrategy matchingStrategy = new LeastActiveDriverStrategy();
FareStrategy fareStrategy = new PeakHourFareStrategy();
RideService rideService = new RideService(driverService, matchingStrategy, fareStrategy);
```

## Ride Lifecycle

```
REQUESTED → ASSIGNED → COMPLETED
                ↓
            CANCELLED (no driver available)
```

Fare is calculated and a `FareReceipt` is attached to the ride only when it is completed.

package app;

import car.Car;
import car.CarType;
import car.Passengers;
import config.Config;
import logging.LoggerFactory;
import station.CarStation;
import station.StationFactory;
import station.StationStats;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StationDemo {
    public static void main(String[] args) throws IOException {
        String configFile = args.length == 0 ? "stations.conf" : args[0];
        Config config = Config.load(configFile);
        StationStats stats = new StationStats();
        StationFactory factory = new StationFactory(stats, new LoggerFactory(config));

        List<CarStation> stations = new ArrayList<>();
        String prefix = "station.";
        for (var entry : config.entries()) {
            if (entry.getKey().startsWith(prefix)) {
                String name = entry.getKey().substring(prefix.length());
                stations.add(factory.create(name, entry.getValue()));
            }
        }

        check(stations.stream().map(CarStation::name).toList()
                        .equals(List.of("north", "south", "express", "east", "west")),
                "Expected all five stations in config order");

        CarStation north = stations.get(0);
        CarStation express = stations.get(2);
        CarStation east = stations.get(3);

        Car electricDiner = new Car(1, CarType.ELECTRIC, Passengers.PEOPLE, true, 10);
        Car gasDiner = new Car(2, CarType.GAS, Passengers.PEOPLE, true, 20);
        Car gasNonDiner = new Car(3, CarType.GAS, Passengers.ROBOTS, false, 30);

        check(north.canServe(electricDiner) && !north.canServe(gasDiner),
                "North should match fuel as well as dining");
        check(express.canServe(gasNonDiner) && !express.canServe(gasDiner),
                "Express can fuel gas cars that skip dinner");
        check(east.canServe(gasDiner), "East should serve the gas car whose people want dinner");

        north.addCar(electricDiner);
        east.addCar(gasDiner);
        express.addCar(gasNonDiner);
        stations.forEach(CarStation::serveCars);
        stations.forEach(CarStation::serveCars);

        check(stats.refueledCount(CarType.ELECTRIC) == 1, "Expected one electric car");
        check(stats.refueledCount(CarType.GAS) == 2, "Expected two gas cars");
        check(stats.dinnerCount(Passengers.PEOPLE) == 2, "Expected two people dinners");
        check(stats.dinnerCount(Passengers.ROBOTS) == 0, "Expected no robot dinners");
        System.out.println("All station checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
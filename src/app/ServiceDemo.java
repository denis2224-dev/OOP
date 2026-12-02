// AI help

package app;

import car.Car;
import car.CarType;
import car.Passengers;
import config.Config;
import logging.Logger;
import logging.LoggerFactory;
import station.StationStats;
import station.service.Dineable;
import station.service.ElectricStation;
import station.service.GasStation;
import station.service.NoDining;
import station.service.PeopleDinner;
import station.service.Refuelable;
import station.service.RobotDinner;

import java.io.IOException;

public class ServiceDemo {
    public static void main(String[] args) throws IOException {
        Logger logger = new LoggerFactory(Config.load("stations.conf")).create("ServiceDemo");
        StationStats stats = new StationStats();

        Refuelable north = new ElectricStation(stats, logger);
        Refuelable south = new ElectricStation(stats, logger);
        Refuelable gas = new GasStation(stats, logger);
        Dineable people = new PeopleDinner(stats, logger);
        Dineable robots = new RobotDinner(stats, logger);
        Dineable none = new NoDining();

        Car first = new Car(1, CarType.ELECTRIC, Passengers.PEOPLE, true, 10);
        Car second = new Car(2, CarType.ELECTRIC, Passengers.ROBOTS, true, 20);
        Car third = new Car(3, CarType.GAS, Passengers.PEOPLE, false, 40);

        check(north.accepts(first.type()) && !north.accepts(third.type()),
                "Electric service should only accept electric cars");
        check(gas.accepts(third.type()) && !gas.accepts(first.type()),
                "Gas service should only accept gas cars");
        check(people.accepts(Passengers.PEOPLE) && !people.accepts(Passengers.ROBOTS),
                "People dinner should only accept people");
        check(robots.accepts(Passengers.ROBOTS) && !robots.accepts(Passengers.PEOPLE),
                "Robot dinner should only accept robots");
        check(!none.accepts(Passengers.PEOPLE) && !none.accepts(Passengers.ROBOTS),
                "NoDining should never accept passengers for dinner");

        people.serveDinner(first);
        north.refuel(first);
        robots.serveDinner(second);
        south.refuel(second);
        none.serveDinner(third);
        gas.refuel(third);

        check(stats.refueledCount(CarType.ELECTRIC) == 2 && stats.consumption(CarType.ELECTRIC) == 30,
                "Both electric services should contribute to the same totals");
        check(stats.refueledCount(CarType.GAS) == 1 && stats.consumption(CarType.GAS) == 40,
                "Expected one gas car and 40 units of consumption");
        check(stats.dinnerCount(Passengers.PEOPLE) == 1 && stats.dinnerCount(Passengers.ROBOTS) == 1,
                "Expected one people dinner and one robot dinner");
        System.out.println("All service checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
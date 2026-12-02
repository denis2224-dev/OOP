package station.service;

import car.Car;
import car.Passengers;
import logging.Logger;
import station.StationStats;

public final class RobotDinner implements Dineable {
    private final StationStats stats;
    private final Logger logger;

    public RobotDinner(StationStats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.ROBOTS;
    }

    @Override
    public void serveDinner(Car car) {
        if (!car.isDining() || !accepts(car.passengers())) {
            throw new IllegalArgumentException("RobotDinner requires robots who want dinner");
        }

        logger.info("Serving dinner to robots in car %", car.id());
        stats.recordDinner(car.passengers());
    }
}
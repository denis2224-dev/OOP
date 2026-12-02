package station.service;

import car.Car;
import car.Passengers;
import logging.Logger;
import station.StationStats;

public final class PeopleDinner implements Dineable {
    private final StationStats stats;
    private final Logger logger;

    public PeopleDinner(StationStats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.PEOPLE;
    }

    @Override
    public void serveDinner(Car car) {
        if (!car.isDining() || !accepts(car.passengers())) {
            throw new IllegalArgumentException("PeopleDinner requires people who want dinner");
        }

        logger.info("Serving dinner to people in car %", car.id());
        stats.recordDinner(car.passengers());
    }
}
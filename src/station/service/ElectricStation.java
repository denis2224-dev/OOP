package station.service;

import car.Car;
import car.CarType;
import logging.Logger;
import station.StationStats;

public final class ElectricStation implements Refuelable {
    private final StationStats stats;
    private final Logger logger;

    public ElectricStation(StationStats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(CarType type) {
        return type == CarType.ELECTRIC;
    }

    @Override
    public void refuel(Car car) {
        if (!accepts(car.type())) {
            throw new IllegalArgumentException("ElectricStation requires an electric car");
        }

        logger.info("Refueling electric car %", car.id());
        stats.recordRefuel(car);
    }
}
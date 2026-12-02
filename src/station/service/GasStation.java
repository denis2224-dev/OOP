package station.service;

import car.Car;
import car.CarType;
import logging.Logger;
import station.StationStats;

public final class GasStation implements Refuelable {
    private final StationStats stats;
    private final Logger logger;

    public GasStation(StationStats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(CarType type) {
        return type == CarType.GAS;
    }

    @Override
    public void refuel(Car car) {
        if (!accepts(car.type())) {
            throw new IllegalArgumentException("GasStation requires a gas car");
        }

        logger.info("Refueling gas car %", car.id());
        stats.recordRefuel(car);
    }
}
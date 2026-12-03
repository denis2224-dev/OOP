package station;

import car.Car;
import logging.Logger;

import java.util.List;

public final class Dispatcher {
    private final List<CarStation> stations;
    private final int serveEvery;
    private final Logger logger;
    private int arrivalsSinceService;

    public Dispatcher(List<CarStation> stations, int serveEvery, Logger logger) {
        if (serveEvery <= 0) {
            throw new IllegalArgumentException("Service interval must be positive");
        }
        this.stations = List.copyOf(stations);
        this.serveEvery = serveEvery;
        this.logger = logger;
    }

    public void dispatch(Car car) throws NoStationException {
        boolean queued = enqueueAtFirstAvailableStation(car);

        arrivalsSinceService++;
        if (arrivalsSinceService == serveEvery) {
            finish();
        }

        if (!queued) {
            throw new NoStationException(car.id());
        }
    }

    public void finish() {
        for (CarStation station : stations) {
            station.serveCars();
        }
        arrivalsSinceService = 0;
    }

    private boolean enqueueAtFirstAvailableStation(Car car) {
        for (CarStation station : stations) {
            if (!station.canServe(car)) {
                continue;
            }
            if (station.isFull()) {
                logger.warn("Station % is full for car %. Trying the next station",
                        station.name(), car.id());
                continue;
            }
            station.addCar(car);
            return true;
        }
        return false;
    }
}
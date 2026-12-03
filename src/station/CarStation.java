package station;

import car.Car;
import logging.Logger;
import queue.Queue;
import station.service.Dineable;
import station.service.Refuelable;

import java.util.Objects;

public final class CarStation {
    private final String name;
    private final Queue<Car> queue;
    private final Refuelable fuel;
    private final Dineable dining;
    private final Logger logger;

    public CarStation(
            String name,
            Queue<Car> queue,
            Refuelable fuel,
            Dineable dining,
            Logger logger
    ) {
        this.name = Objects.requireNonNull(name, "Station name is required");
        this.queue = Objects.requireNonNull(queue, "Queue is required");
        this.fuel = Objects.requireNonNull(fuel, "Fuel service is required");
        this.dining = Objects.requireNonNull(dining, "Dining service is required");
        this.logger = Objects.requireNonNull(logger, "Logger is required");
    }

    public String name() {
        return name;
    }

    public boolean isFull() {
        return queue.isFull();
    }

    public boolean canServe(Car car) {
        return fuel.accepts(car.type())
                && (!car.isDining() || dining.accepts(car.passengers()));
    }

    public void addCar(Car car) {
        if (!canServe(car)) {
            throw new IllegalArgumentException(name + " cannot serve car " + car.id());
        }

        queue.enqueue(car);
        logger.trace("Added car % to station %", car.id(), name);
    }

    public void serveCars() {
        int served = 0;
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.isDining()) {
                dining.serveDinner(car);
            }
            fuel.refuel(car);
            served++;
        }

        if (served > 0) {
            logger.info("Station % served % cars", name, served);
        }
    }
}
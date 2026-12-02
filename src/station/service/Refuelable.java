package station.service;

import car.Car;
import car.CarType;

public interface Refuelable {
    boolean accepts(CarType type);

    void refuel(Car car);
}
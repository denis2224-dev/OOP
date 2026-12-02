package station.service;

import car.Car;
import car.Passengers;

public interface Dineable {
    boolean accepts(Passengers passengers);

    void serveDinner(Car car);
}
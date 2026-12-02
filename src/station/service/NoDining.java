package station.service;

import car.Car;
import car.Passengers;

public final class NoDining implements Dineable {
    @Override
    public boolean accepts(Passengers passengers) {
        return false;
    }

    @Override
    public void serveDinner(Car car) {
        // A station without a restaurant has no dining action.
    }
}
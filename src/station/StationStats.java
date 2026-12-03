package station;

import car.Car;
import car.CarType;
import car.Passengers;

import java.util.EnumMap;

public final class StationStats {
    private final EnumMap<CarType, Integer> refueled = new EnumMap<>(CarType.class);
    private final EnumMap<CarType, Long> consumption = new EnumMap<>(CarType.class);
    private final EnumMap<Passengers, Integer> servedPassengers = new EnumMap<>(Passengers.class);
    private final EnumMap<Passengers, Integer> dinners = new EnumMap<>(Passengers.class);

    public void recordRefuel(Car car) {
        refueled.merge(car.type(), 1, Integer::sum);
        consumption.merge(car.type(), (long) car.consumption(), Long::sum);
        servedPassengers.merge(car.passengers(), 1, Integer::sum);
    }

    public void recordDinner(Passengers passengers) {
        dinners.merge(passengers, 1, Integer::sum);
    }

    public int refueledCount(CarType type) {
        return refueled.getOrDefault(type, 0);
    }

    public long consumption(CarType type) {
        return consumption.getOrDefault(type, 0L);
    }

    public int passengerCount(Passengers passengers) {
        return servedPassengers.getOrDefault(passengers, 0);
    }

    public int dinnerCount(Passengers passengers) {
        return dinners.getOrDefault(passengers, 0);
    }
}
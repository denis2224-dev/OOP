package car.input;

import car.Car;
import car.CarType;
import car.Passengers;

final class CarParser {
    private CarParser() {
    }

    static Car parse(String id, String type, String passengers, String isDining, String consumption) throws InvalidCarException {
        int carId = integer(id, "id");
        CarType carType = enumValue(CarType.class, "type", type);
        Passengers carPassengers = enumValue(Passengers.class, "passengers", passengers);
        boolean dining = switch (isDining) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new InvalidCarException("isDining must be true or false: " + isDining);
        };
        int amount = integer(consumption, "consumption");
        if (amount < 0) {
            throw new InvalidCarException("consumption cannot be negative: " + amount);
        }
        return new Car(carId, carType, carPassengers, dining, amount);
    }

    private static int integer(String value, String field) throws InvalidCarException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new InvalidCarException(field + " must be an integer: " + value);
        }
    }

    private static <E extends Enum<E>> E enumValue(Class<E> enumType, String field, String value)
            throws InvalidCarException {
        try {
            return Enum.valueOf(enumType, value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidCarException("unknown " + field + ": " + value);
        }
    }
}
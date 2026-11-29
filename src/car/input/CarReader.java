package car.input;

import car.Car;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface CarReader {
    Result read(Path path) throws IOException;

    record Result(List<Car> cars, int rejected) {
        public Result {
            cars = List.copyOf(cars);
        }
    }
}
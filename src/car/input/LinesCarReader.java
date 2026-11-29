package car.input;

import car.Car;
import logging.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class LinesCarReader implements CarReader {
    private final Logger logger;

    public LinesCarReader(Logger logger) {
        this.logger = logger;
    }

    @Override
    public Result read(Path path) throws IOException {
        List<Car> cars = new ArrayList<>();
        int rejected = 0;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.strip().split("\\s+");
                try {
                    if (fields.length != 5) {
                        throw new InvalidCarException("expected 5 fields, got " + fields.length);
                    }

                    Car car = CarParser.parse(fields[0], fields[1], fields[2], fields[3], fields[4]);
                    cars.add(car);
                    logger.trace("Read car %", car.id());
                } catch (InvalidCarException exception) {
                    rejected++;
                    logger.error("Rejected % line % (car %): %",
                            path, lineNumber, fields[0], exception.getMessage());
                }
            }
        }

        return new Result(cars, rejected);
    }
}
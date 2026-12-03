package station;

import car.Car;
import config.ConfigException;
import logging.Logger;
import logging.LoggerFactory;
import queue.CircularQueue;
import queue.LinkedQueue;
import queue.Queue;
import queue.TwoStackQueue;
import station.service.Dineable;
import station.service.ElectricStation;
import station.service.GasStation;
import station.service.NoDining;
import station.service.PeopleDinner;
import station.service.Refuelable;
import station.service.RobotDinner;

public final class StationFactory {
    private final StationStats stats;
    private final LoggerFactory loggers;

    public StationFactory(StationStats stats, LoggerFactory loggers) {
        this.stats = stats;
        this.loggers = loggers;
    }

    public CarStation create(String name, String definition) {
        if (name.isBlank()) {
            throw invalid(name, "station name is required");
        }

        String[] fields = definition.strip().split("\\s+");
        if (fields.length < 3 || fields.length > 4) {
            throw invalid(name, "expected FUEL DINING QUEUE [CAPACITY]");
        }

        Logger logger = loggers.create(name);
        Refuelable fuel = switch (fields[0]) {
            case "ELECTRIC" -> new ElectricStation(stats, logger);
            case "GAS" -> new GasStation(stats, logger);
            default -> throw invalid(name, "unknown fuel: " + fields[0]);
        };
        Dineable dining = switch (fields[1]) {
            case "PEOPLE" -> new PeopleDinner(stats, logger);
            case "ROBOTS" -> new RobotDinner(stats, logger);
            case "NONE" -> new NoDining();
            default -> throw invalid(name, "unknown dining service: " + fields[1]);
        };
        Queue<Car> queue = createQueue(name, fields);

        CarStation station = new CarStation(name, queue, fuel, dining, logger);
        logger.info("Built station % (fuel=%, dining=%, queue=%)",
                name, fields[0], fields[1], fields[2]);
        return station;
    }

    private static Queue<Car> createQueue(String name, String[] fields) {
        return switch (fields[2]) {
            case "circular" -> new CircularQueue<>(circularCapacity(name, fields));
            case "linked" -> {
                checkUnboundedCapacity(name, fields);
                yield new LinkedQueue<>();
            }
            case "two-stack" -> {
                checkUnboundedCapacity(name, fields);
                yield new TwoStackQueue<>();
            }
            default -> throw invalid(name, "unknown queue type: " + fields[2]);
        };
    }

    private static int circularCapacity(String name, String[] fields) {
        if (fields.length != 4) {
            throw invalid(name, "circular queue requires a capacity");
        }

        int capacity;
        try {
            capacity = Integer.parseInt(fields[3]);
        } catch (NumberFormatException exception) {
            throw invalid(name, "invalid capacity: " + fields[3]);
        }
        if (capacity < 1) {
            throw invalid(name, "circular queue capacity must be positive");
        }
        return capacity;
    }

    private static void checkUnboundedCapacity(String name, String[] fields) {
        if (fields.length == 4 && !fields[3].equals("0")) {
            throw invalid(name, fields[2] + " queue expects no capacity or 0");
        }
    }

    private static ConfigException invalid(String name, String reason) {
        return new ConfigException("station." + name + ": " + reason);
    }
}
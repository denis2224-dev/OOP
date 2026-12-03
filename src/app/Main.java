package app;

import car.Car;
import car.CarType;
import car.Passengers;
import car.input.CarReader;
import car.input.JsonCarReader;
import car.input.LinesCarReader;
import com.google.gson.JsonObject;
import config.Config;
import config.ConfigException;
import logging.Logger;
import logging.LoggerFactory;
import station.CarStation;
import station.Dispatcher;
import station.NoStationException;
import station.StationFactory;
import station.StationStats;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java app.Main <config-file>");
            System.exit(1);
            return;
        }

        Config config;
        try {
            config = Config.load(args[0]);
        } catch (NoSuchFileException exception) {
            System.err.println("ERROR: Config file does not exist: " + args[0]);
            System.exit(1);
            return;
        } catch (IOException exception) {
            System.err.println("ERROR: Could not read config: " + exception.getMessage());
            System.exit(1);
            return;
        }

        try {
            run(config);
        } catch (IOException exception) {
            System.err.println("ERROR: Could not read cars: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void run(Config config) throws IOException {
        String input = config.get("input");
        if (input == null || input.isBlank()) {
            throw new ConfigException("Missing input file. Set input = cars.txt or cars.json");
        }

        int serveEvery = readServeEvery(config);
        Long seed = readSeed(config);
        LoggerFactory loggers = new LoggerFactory(config);
        Logger logger = loggers.create("Dispatcher");
        StationStats stats = new StationStats();

        StationFactory factory = new StationFactory(stats, loggers);
        List<CarStation> stations = loadStations(config, factory, logger);
        Dispatcher dispatcher = new Dispatcher(stations, serveEvery, logger);

        CarReader reader = selectReader(input, loggers.create("CarReader"));
        CarReader.Result result = reader.read(Path.of(input));
        int unserved = 0;
        for (Car car : result.cars()) {
            try {
                dispatcher.dispatch(car);
            } catch (NoStationException exception) {
                logger.error(exception.getMessage());
                unserved++;
            }
        }
        dispatcher.finish();

        String json = summary(stats, result.rejected(), unserved, seed);
        logger.info("Final statistics %", json);
        System.out.println(json);
    }

    private static List<CarStation> loadStations(Config config, StationFactory factory, Logger logger) {
        List<CarStation> stations = new ArrayList<>();
        String prefix = "station.";

        for (var entry : config.entries()) {
            if (!entry.getKey().startsWith(prefix)) {
                continue;
            }

            String name = entry.getKey().substring(prefix.length());
            try {
                stations.add(factory.create(name, entry.getValue()));
            } catch (ConfigException exception) {
                logger.error("Skipping invalid station. %", exception.getMessage());
            }
        }
        return stations;
    }

    private static CarReader selectReader(String input, Logger logger) {
        if (input.endsWith(".txt")) {
            return new LinesCarReader(logger);
        }
        if (input.endsWith(".json")) {
            return new JsonCarReader(logger);
        }
        throw new ConfigException("Unsupported car input file: " + input);
    }

    private static int readServeEvery(Config config) {
        String value = config.getOr("serve.every", "5");
        int interval;
        try {
            interval = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new ConfigException("serve.every must be a positive integer: " + value);
        }
        if (interval <= 0) {
            throw new ConfigException("serve.every must be a positive integer: " + value);
        }
        return interval;
    }

    private static Long readSeed(Config config) {
        String value = config.get("seed");
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new ConfigException("seed must be an integer: " + value);
        }
    }

    private static String summary(StationStats stats, int rejected, int unserved, Long seed) {
        int electric = stats.refueledCount(CarType.ELECTRIC);
        int gas = stats.refueledCount(CarType.GAS);
        int peopleDinners = stats.dinnerCount(Passengers.PEOPLE);
        int robotDinners = stats.dinnerCount(Passengers.ROBOTS);
        int served = electric + gas;
        int dining = peopleDinners + robotDinners;

        JsonObject summary = new JsonObject();
        summary.addProperty("SEED", seed);
        summary.addProperty("TOTAL", served + rejected + unserved);
        summary.addProperty("REJECTED", rejected);
        summary.addProperty("ELECTRIC", electric);
        summary.addProperty("GAS", gas);
        summary.addProperty("PEOPLE", stats.passengerCount(Passengers.PEOPLE));
        summary.addProperty("ROBOTS", stats.passengerCount(Passengers.ROBOTS));
        summary.addProperty("DINING", dining);
        summary.addProperty("NOT_DINING", served - dining);

        JsonObject diningBy = new JsonObject();
        diningBy.addProperty("PEOPLE", peopleDinners);
        diningBy.addProperty("ROBOTS", robotDinners);
        summary.add("DINING_BY", diningBy);

        JsonObject consumption = new JsonObject();
        consumption.addProperty("ELECTRIC", stats.consumption(CarType.ELECTRIC));
        consumption.addProperty("GAS", stats.consumption(CarType.GAS));
        summary.add("CONSUMPTION", consumption);

        summary.addProperty("SERVED", served);
        summary.addProperty("UNSERVED", unserved);
        return summary.toString();
    }
}
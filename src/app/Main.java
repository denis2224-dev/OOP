package app;

import car.input.CarReader;
import car.input.JsonCarReader;
import car.input.LinesCarReader;
import config.Config;
import config.ConfigException;
import logging.Logger;
import logging.LoggerFactory;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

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

        String input = config.get("input");
        if (input == null || input.isBlank()) {
            throw new ConfigException("Missing input file. Set input = cars.txt or cars.json");
        }

        Path path = Path.of(input);
        LoggerFactory factory = new LoggerFactory(config);
        Logger logger = factory.create("CarReader");

        CarReader reader;
        if (input.endsWith(".txt")) {
            reader = new LinesCarReader(logger);
        } else if (input.endsWith(".json")) {
            reader = new JsonCarReader(logger);
        } else {
            throw new ConfigException("Unsupported car input file: " + path);
        }

        try {
            CarReader.Result result = reader.read(path);
            int valid = result.cars().size();
            System.out.printf("TOTAL=%d VALID=%d REJECTED=%d%n",
                    valid + result.rejected(), valid, result.rejected());
        } catch (IOException exception) {
            System.err.println("ERROR: Could not read cars: " + exception.getMessage());
            System.exit(1);
        }
    }
}

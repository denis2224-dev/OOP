package car.input;

import car.Car;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import logging.Logger;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class JsonCarReader implements CarReader {
    private static final Gson GSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    private final Logger logger;

    public JsonCarReader(Logger logger) {
        this.logger = logger;
    }

    @Override
    public Result read(Path path) throws IOException {
        JsonElement root;
        try (Reader reader = Files.newBufferedReader(path)) {
            root = GSON.fromJson(reader, JsonElement.class);
        } catch (JsonParseException exception) {
            throw new IOException("Invalid JSON in " + path + ": " + exception.getMessage(), exception);
        }

        if (root == null || !root.isJsonArray()) {
            throw new IOException("Expected a JSON array of cars in " + path);
        }

        JsonArray records = root.getAsJsonArray();
        List<Car> cars = new ArrayList<>();
        int rejected = 0;

        for (int i = 0; i < records.size(); i++) {
            String location = "record " + (i + 1);
            try {
                JsonElement record = records.get(i);
                if (!record.isJsonObject()) {
                    throw new InvalidCarException("expected a car object");
                }

                JsonObject object = record.getAsJsonObject();
                String id = field(object, "id", JsonPrimitive::isNumber, "a number");
                location += " (car " + id + ")";
                Car car = CarParser.parse(
                        id,
                        field(object, "type", JsonPrimitive::isString, "a string"),
                        field(object, "passengers", JsonPrimitive::isString, "a string"),
                        field(object, "isDining", JsonPrimitive::isBoolean, "a boolean"),
                        field(object, "consumption", JsonPrimitive::isNumber, "a number")
                );

                cars.add(car);
                logger.trace("Read car %", car.id());
            } catch (InvalidCarException exception) {
                rejected++;
                logger.error("Rejected % %: %", path, location, exception.getMessage());
            }
        }

        return new Result(cars, rejected);
    }

    private static String field(
            JsonObject object, String name, Predicate<JsonPrimitive> matches, String expected
    ) throws InvalidCarException {
        JsonElement value = object.get(name);
        if (value == null || value.isJsonNull()) {
            throw new InvalidCarException("missing or null field: " + name);
        }
        if (!value.isJsonPrimitive() || !matches.test(value.getAsJsonPrimitive())) {
            throw new InvalidCarException(name + " must be " + expected);
        }
        return value.getAsString();
    }
}
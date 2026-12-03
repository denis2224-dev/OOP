package config;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class Config {
    private final Map<String, String> values;

    private Config(Map<String, String> values) {
        this.values = Collections.unmodifiableMap(values);
    }

    public static Config load(String fileName) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of(fileName))) {
            int lineNumber = 0;
            String line;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.strip();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int separator = trimmed.indexOf('=');
                if (separator <= 0) {
                    throw new ConfigException(fileName + ":" + lineNumber + ": expected key = value");
                }

                String key = trimmed.substring(0, separator).strip();
                String value = trimmed.substring(separator + 1).strip();
                values.put(key, value);
            }
        }

        return new Config(values);
    }

    public String get(String key) {
        return values.get(key);
    }

    public String getOr(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    public Set<Map.Entry<String, String>> entries() {
        return values.entrySet();
    }
}
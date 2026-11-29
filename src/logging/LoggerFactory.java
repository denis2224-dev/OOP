package logging;

import config.Config;
import config.ConfigException;
import logging.format.Formatter;
import logging.format.JsonFormatter;
import logging.format.PatternFormatter;
import logging.sink.ConsoleSink;
import logging.sink.FileSink;
import logging.sink.MultiSink;
import logging.sink.Sink;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class LoggerFactory {
    private final LogLevel level;
    private final Formatter formatter;
    private final Sink sink;

    public LoggerFactory(Config config) {
        Map<String, String> defaults = new LinkedHashMap<>();
        this.level = parseLevel(setting(config, "log.level", "INFO", defaults));
        this.formatter = createFormatter(config, defaults);
        this.sink = createSink(config, defaults);

        Logger startupLogger = new Logger("LoggerFactory", LogLevel.WARN, formatter, sink);
        defaults.forEach((key, value) ->
                startupLogger.warn("Missing %, using default %", key, value)
        );
    }

    public Logger create(String name) {
        return new Logger(name, level, formatter, sink);
    }

    private static LogLevel parseLevel(String value) {
        try {
            return LogLevel.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ConfigException("Unknown log.level: " + value);
        }
    }

    private static Formatter createFormatter(Config config, Map<String, String> defaults) {
        String format = setting(config, "log.format", "pattern", defaults);
        return switch (format.toLowerCase(Locale.ROOT)) {
            case "pattern" -> new PatternFormatter(
                    setting(config, "log.pattern", "[%t] [%l] %n: %m", defaults)
            );
            case "json", "structured" -> new JsonFormatter();
            default -> throw new ConfigException("Unknown log.format: " + format);
        };
    }

    private static Sink createSink(Config config, Map<String, String> defaults) {
        String configuredSinks = setting(config, "log.sinks", "console", defaults);
        List<Sink> sinks = new ArrayList<>();

        for (String entry : configuredSinks.split(",", -1)) {
            String sinkName = entry.strip();
            switch (sinkName.toLowerCase(Locale.ROOT)) {
                case "console" -> sinks.add(new ConsoleSink());
                case "file" -> {
                    String fileName = setting(config, "log.file", "app.log", defaults);
                    if (fileName.isEmpty()) {
                        throw new ConfigException("log.file cannot be empty");
                    }
                    sinks.add(new FileSink(fileName));
                }
                default -> throw new ConfigException("Unknown log sink: '" + sinkName + "'");
            }
        }

        if (sinks.size() == 1) {
            return sinks.getFirst();
        }
        return new MultiSink(sinks);
    }

    private static String setting(
            Config config, String key, String fallback, Map<String, String> defaults
    ) {
        String value = config.get(key);
        if (value == null) {
            defaults.put(key, fallback);
            return fallback;
        }
        return value;
    }
}
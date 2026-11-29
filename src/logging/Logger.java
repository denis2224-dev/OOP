package logging;

import logging.format.Formatter;
import logging.sink.Sink;

import java.util.Objects;

public class Logger {
    private final String name;
    private final LogLevel level;
    private final Formatter formatter;
    private final Sink sink;

    public Logger(String name, LogLevel level, Formatter formatter, Sink sink) {
        this.name = Objects.requireNonNull(name, "Logger name cannot be null");
        this.level = Objects.requireNonNull(level, "Log level cannot be null");
        this.formatter = Objects.requireNonNull(formatter, "Formatter cannot be null");
        this.sink = Objects.requireNonNull(sink, "Sink cannot be null");
    }

    public void log(LogLevel messageLevel, String message, Object... args) {
        Objects.requireNonNull(messageLevel, "Message level cannot be null");
        Objects.requireNonNull(message, "Message cannot be null");

        if (!level.allows(messageLevel)) {
            return;
        }

        String line = formatter.format(messageLevel, name, message, args);
        sink.write(line);
    }

    public void trace(String message, Object... args) {
        log(LogLevel.TRACE, message, args);
    }

    public void info(String message, Object... args) {
        log(LogLevel.INFO, message, args);
    }

    public void warn(String message, Object... args) {
        log(LogLevel.WARN, message, args);
    }

    public void error(String message, Object... args) {
        log(LogLevel.ERROR, message, args);
    }
}

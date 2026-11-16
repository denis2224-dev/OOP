package logging;

import java.util.Objects;

public class Logger {
    private static LogLevel level = LogLevel.INFO;

    private final String name;
    private final Formatter formatter;
    private final ConsoleSink sink;

    public Logger(String name) {
        this(name, new Formatter(), new ConsoleSink());
    }

    public Logger(String name, Formatter formatter, ConsoleSink sink) {
        this.name = Objects.requireNonNull(name, "logging.Logger name cannot be null");
        this.formatter = Objects.requireNonNull(formatter, "logging.Formatter cannot be null");
        this.sink = Objects.requireNonNull(sink, "Sink cannot be null");
    }

    public static void setLevel(LogLevel newLevel) {
        level = Objects.requireNonNull(newLevel, "Log level cannot be null");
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

package logging.format;

import logging.LogLevel;

public interface Formatter {
    String format(LogLevel level, String name, String message, Object... args);
}

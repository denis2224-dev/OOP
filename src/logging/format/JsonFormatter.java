package logging.format;

import logging.LogLevel;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JsonFormatter implements Formatter {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String format(LogLevel level, String name, String message, Object... args) {
        String time = LocalTime.now().format(TIME_FORMAT);
        String formattedMessage = MessageArguments.format(message, args);

        return "{\"time\":" + quote(time)
                + ",\"level\":" + quote(level.name())
                + ",\"logger\":" + quote(name)
                + ",\"message\":" + quote(formattedMessage)
                + "}";
    }

    private static String quote(String value) {
        StringBuilder json = new StringBuilder().append('"');

        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> {
                    if (character < ' ' || Character.isSurrogate(character)) {
                        json.append(String.format("\\u%04x", (int) character));
                    } else {
                        json.append(character);
                    }
                }
            }
        }

        return json.append('"').toString();
    }
}

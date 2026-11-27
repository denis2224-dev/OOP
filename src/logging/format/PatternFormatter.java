package logging.format;

import logging.LogLevel;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class PatternFormatter implements Formatter {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String pattern;

    public PatternFormatter() {
        this("[%t] [%l] %n: %m");
    }

    public PatternFormatter(String pattern) {
        this.pattern = Objects.requireNonNull(pattern, "Log pattern cannot be null");
    }

    @Override
    public String format(LogLevel messageLevel, String name, String message, Object... args) {
        String formattedMessage = MessageArguments.format(message, args);
        String time = LocalTime.now().format(TIME_FORMAT);
        String randomPhrase = null;

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < pattern.length(); i++) {
            char current = pattern.charAt(i);

            if (current != '%' || i + 1 >= pattern.length()) {
                result.append(current);
                continue;
            }

            char placeholder = pattern.charAt(i + 1);

            switch (placeholder) {
                case 't':
                    result.append(time);
                    break;
                case 'l':
                    result.append(messageLevel.name());
                    break;
                case 'n':
                    result.append(name);
                    break;
                case 'm':
                    result.append(formattedMessage);
                    break;
                case 'r':
                    if (randomPhrase == null) {
                        randomPhrase = messageLevel.randomPhrase();
                    }

                    result.append(randomPhrase);
                    break;
                default:
                    result.append('%').append(placeholder);
                    break;
            }

            i++;
        }
        return result.toString();
    }
}

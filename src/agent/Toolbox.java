package agent;

import logging.Logger;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Toolbox {
    private final Logger logger;

    public Toolbox(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "Logger cannot be null");
    }

    public String run(String toolName, String input) {
        logger.trace("Running tool %", toolName);

        try {
            return switch (toolName) {
                case "get_time" -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                case "get_date" -> LocalDate.now().toString();
                case "calculator" -> calculate(input);
                default -> throw new IllegalArgumentException("Unknown tool: " + toolName);
            };
        } catch (IllegalArgumentException | ArithmeticException e) {
            logger.error("Tool % failed: %", toolName, e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }

    private String calculate(String input) {
        String[] parts = input.trim().split("\\s+");

        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Use two numbers and an operator separated by spaces, e.g. 12 * 7");
        }

        BigDecimal left;
        BigDecimal right;

        try {
            left = new BigDecimal(parts[0]);
            right = new BigDecimal(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Both operands must be valid numbers", e);
        }

        BigDecimal result = switch (parts[1]) {
            case "+" -> left.add(right);
            case "-" -> left.subtract(right);
            case "*" -> left.multiply(right);
            case "/" -> left.divide(right, MathContext.DECIMAL64);
            default -> throw new IllegalArgumentException("Supported operators are +, -, *, /");
        };

        return result.stripTrailingZeros().toPlainString();
    }
}
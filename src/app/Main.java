package app;

import config.Config;
import logging.Logger;
import logging.LoggerFactory;

import java.io.IOException;
import java.nio.file.NoSuchFileException;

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

        LoggerFactory factory = new LoggerFactory(config);
        Logger demoLogger = factory.create("Demo");
        Logger validatorLogger = factory.create("Parentheses");

        ParenthesesValidator validator = new ParenthesesValidator(validatorLogger);
        String[] inputs = {"()", ")((()))", "(", "(())((()())())"};

        demoLogger.info("Pair found at % and %", 3, 7);
        demoLogger.info("Processed % items (100%% complete)", 80);
        demoLogger.info("Missing: % and %", 3);
        demoLogger.info("Extra: %", 3, 7);
        demoLogger.info("Ratio is 100%n");

        demoLogger.info("Checking sample inputs");
        for (String input : inputs) {
            validator.isValid(input);
        }
    }
}
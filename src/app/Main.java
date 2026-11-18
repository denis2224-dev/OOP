package app;

import agent.Agent;
import agent.Memory;
import logging.ConsoleSink;
import logging.Formatter;
import logging.LogLevel;
import logging.Logger;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Logger.setLevel(LogLevel.TRACE);
        Formatter.setFormat("[%l] %n: %m | %r");

        Logger standalone = new Logger("Standalone");
        standalone.info("Default logger ready");

        Formatter sharedFormatter = new Formatter();
        ConsoleSink sharedSink = new ConsoleSink();
        Logger demoLogger = new Logger("Demo", sharedFormatter, sharedSink);
        Logger validatorLogger = new Logger("Parentheses", sharedFormatter, sharedSink);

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

        if (args.length != 1) {
            demoLogger.warn("Pass the LM Studio model identifier as one argument");
            return;
        }

        Logger agentLogger = new Logger("Agent", sharedFormatter, sharedSink);
        Agent agent = new Agent(
                "Darth Vader",
                "You are a Sith Lord.",
                args[0],
                Memory.tier1(),
                agentLogger
        );

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.print("You> ");

                if (!input.hasNextLine()) {
                    break;
                }

                String userMessage = input.nextLine().trim();

                if (userMessage.equalsIgnoreCase("quit")) {
                    break;
                }

                if (userMessage.isEmpty()) {
                    continue;
                }

                try {
                    String answer = agent.chat(userMessage);
                    System.out.println("Agent> " + answer);
                } catch (IOException e) {
                    agentLogger.error("Chat request failed: %", e.toString());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    agentLogger.error("Chat request was interrupted");
                    break;
                }
            }
        }
    }
}

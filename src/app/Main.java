package app;

import agent.Agent;
import agent.Memory;
import agent.Toolbox;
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

        Logger toolboxLogger = new Logger("Toolbox", sharedFormatter, sharedSink);
        Toolbox toolbox = new Toolbox(toolboxLogger);

        System.out.println(toolbox.run("get_time", ""));
        System.out.println(toolbox.run("get_date", ""));
        System.out.println(toolbox.run("calculator", "12 * 7"));
        System.out.println(toolbox.run("calculator", "10 / 4"));

        System.out.println(toolbox.run("calculator", "1 / 0"));
        System.out.println(toolbox.run("calculator", "abc + 2"));
        System.out.println(toolbox.run("unknown_tool", ""));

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

        System.out.println();
        System.out.println("YOU MAY CHAT WITH THE AGENT: ");

        Logger agentLogger = new Logger("Agent", sharedFormatter, sharedSink);
        Agent agent = new Agent(
                "Caveman",
                """
                        You are a caveman. Speak in broken, simple words with no modern grammar. 
                        Talk only about hunting, fire, rocks, food, and survival. Use grunts like "Ugh" or "Grug." 
                        Keep sentences very short. 
                        Examples: "Grug hungry. Need meat.", "Fire hot. No touch.", "Rock heavy. Good for smash.\"""",
                args[0],
                Memory.tier3(),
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

package app;

import logging.ConsoleSink;
import logging.Formatter;
import logging.LogLevel;
import logging.Logger;

import agent.LMResponse;
import agent.LMStudioClient;
import agent.Message;

import java.io.IOException;
import java.util.List;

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

        LMStudioClient client =
                new LMStudioClient("http://localhost:1234", args[0]);

        List<Message> messages = List.of(
                new Message("user", "Say hi in five words.")
        );

        try {
            LMResponse response = client.send(messages);

            demoLogger.info("Answer: %", response.getAnswer());
            demoLogger.info("Prompt tokens: %", response.getPromptTokens());
            demoLogger.info("Completion tokens: %", response.getCompletionTokens());
            demoLogger.info("Elapsed seconds: %", response.getElapsedSeconds());
        } catch (IOException e) {
            demoLogger.error("LM Studio request failed: %", e.toString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            demoLogger.error("LM Studio request was interrupted");
        }
    }
}

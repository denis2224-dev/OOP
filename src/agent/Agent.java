package agent;

import logging.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Agent {
    private final String name;
    private final String personality;
    private final LMStudioClient client;
    private final Memory memory;
    private final Logger logger;

    public Agent(String name, String personality, String model, Logger logger) {
        this(name, personality, model, Memory.tier1(), logger);
    }

    public Agent(String name, String personality, String model, Memory memory, Logger logger) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.personality = Objects.requireNonNull(personality, "Personality cannot be null");
        this.memory = Objects.requireNonNull(memory, "Memory cannot be null");
        this.client = new LMStudioClient("http://localhost:1234", model);
        this.logger = Objects.requireNonNull(logger, "Logger cannot be null");
    }

    private Message systemMessage() {
        return new Message(
                "system",
                "Your name is " + name + ". " + personality
        );
    }

    public String chat(String userMessage) throws IOException, InterruptedException {
        List<Message> messages = new ArrayList<>();

        messages.add(systemMessage());
        messages.addAll(memory.getMessages());
        messages.add(new Message("user", userMessage));

        logger.trace("Sending request with % messages", messages.size());
        LMResponse response = client.send(messages);

        double elapsedSeconds = response.getElapsedSeconds();
        String tokensPerSecond = elapsedSeconds > 0
                ? String.format(Locale.ROOT, "%.2f",
                response.getCompletionTokens() / elapsedSeconds)
                : "unavailable";

        logger.info("Prompt tokens: %, completion tokens: %, tokens/sec: %",
                response.getPromptTokens(), response.getCompletionTokens(), tokensPerSecond);

        String answer = response.getAnswer();
        boolean evicted = memory.addExchange(userMessage, answer);
        logger.trace("Saved user message and assistant reply to memory");

        if (evicted) {
            logger.warn("Memory full. Dropped the oldest exchange.");
        }

        return answer;
    }
}
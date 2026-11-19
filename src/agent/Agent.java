package agent;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import logging.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Agent {
    private static final int MAX_TOOL_CALLS = 3;

    private final String name;
    private final String personality;
    private final LMStudioClient client;
    private final Memory memory;
    private final Logger logger;
    private final Toolbox toolbox;

    public Agent(String name, String personality, String model, Logger logger) {
        this(name, personality, model, Memory.tier1(), logger);
    }

    public Agent(String name, String personality, String model, Memory memory, Logger logger) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.personality = Objects.requireNonNull(personality, "Personality cannot be null");
        this.memory = Objects.requireNonNull(memory, "Memory cannot be null");
        this.client = new LMStudioClient("http://localhost:1234", model);
        this.logger = Objects.requireNonNull(logger, "Logger cannot be null");
        this.toolbox = new Toolbox(this.logger);
    }

    private Message systemMessage() {
        return new Message(
                "system",
                "Your name is " + name + ". " + personality + """


                You have these tools:
                - get_time: current local time, with input "".
                - get_date: current local date, with input "".
                - calculator: two numbers and one operator separated by spaces,
                  for example "12 * 7". Operators are +, -, *, /.

                Use calculator for arithmetic and get_time/get_date for current time/date.
                To request a tool, answer ONLY with a JSON object in this form:
                {"tool": "calculator", "input": "12 * 7"}
                The tool and input fields must be strings.
                Wait for the tool result before giving the answer.
                After a tool result, answer normally or request another tool if needed.
                Results starting with ERROR: describe a tool failure.
                For ordinary answers, use plain text.
                """
        );
    }

    public String chat(String userMessage) throws IOException, InterruptedException {
        List<Message> messages = new ArrayList<>();

        messages.add(systemMessage());
        messages.addAll(memory.getMessages());
        messages.add(new Message("user", userMessage));

        int toolCalls = 0;

        while (true) {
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
            if (answer.isBlank()) {
                logger.error("Model returned an empty answer");
                throw new IOException("Model returned an empty answer");
            }

            JsonObject toolCall = parseToolCall(answer);

            if (toolCall == null) {
                boolean evicted = memory.addExchange(userMessage, answer);
                logger.trace("Saved user message and assistant reply to memory");

                if (evicted) {
                    logger.warn("Memory full. Dropped the oldest exchange.");
                }

                return answer;
            }

            if (toolCalls >= MAX_TOOL_CALLS) {
                logger.error("Tool call limit of % reached", MAX_TOOL_CALLS);
                throw new IOException("Tool call limit reached for this question");
            }

            String toolName = toolCall.get("tool").getAsString();
            JsonElement input = toolCall.get("input");
            String toolInput = input == null ? "" : input.getAsString();

            toolCalls++;
            String result = toolbox.run(toolName, toolInput);
            logger.trace("Tool % returned: %", toolName, result);

            messages.add(new Message("assistant", answer));
            messages.add(new Message("user", "Tool " + toolName + " returned: " + result));
        }
    }

    private JsonObject parseToolCall(String answer) throws IOException {
        boolean looksLikeToolCall = answer.contains("\"tool\"");

        try {
            int start = answer.indexOf('{');
            int end = answer.lastIndexOf('}');

            if (start < 0 || end < start) {
                if (looksLikeToolCall) {
                    throw new IllegalArgumentException("Tool request must contain a complete JSON object");
                }
                return null;
            }

            JsonObject toolCall = JsonParser.parseString(answer.substring(start, end + 1)).getAsJsonObject();

            if (!toolCall.has("tool")) {
                return null;
            }

            looksLikeToolCall = true;
            JsonElement toolName = toolCall.get("tool");

            if (!toolName.isJsonPrimitive()
                    || !toolName.getAsJsonPrimitive().isString()
                    || toolName.getAsString().isBlank()) {
                throw new IllegalArgumentException("Tool name must be a non-empty string");
            }

            JsonElement input = toolCall.get("input");
            if (input != null && (!input.isJsonPrimitive() || !input.getAsJsonPrimitive().isString())) {
                throw new IllegalArgumentException("Tool input must be a string");
            }

            return toolCall;
        } catch (JsonParseException | IllegalStateException | IllegalArgumentException e) {
            if (!looksLikeToolCall) {
                return null;
            }

            logger.error("Invalid tool request: %", e.getMessage());
            throw new IOException("Invalid tool request: " + e.getMessage(), e);
        }
    }
}

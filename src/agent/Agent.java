package agent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Agent {
    private final String name;
    private final String personality;
    private final LMStudioClient client;
    private final Memory memory;

    public Agent(String name, String personality, String model) {
        this(name, personality, model, Memory.tier1());
    }

    public Agent(String name, String personality, String model, Memory memory) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.personality = Objects.requireNonNull(personality, "Personality cannot be null");
        this.memory = Objects.requireNonNull(memory, "Memory cannot be null");
        this.client = new LMStudioClient("http://localhost:1234", model);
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

        LMResponse response = client.send(messages);
        String answer = response.getAnswer();

        memory.addExchange(userMessage, answer);
        return answer;
    }
}
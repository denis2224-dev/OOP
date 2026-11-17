package agent;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class Agent {
    private final String name;
    private final String personality;
    private final LMStudioClient client;

    public Agent(String name, String personality, String model) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.personality = Objects.requireNonNull(personality, "Personality cannot be null");
        this.client = new LMStudioClient("http://localhost:1234", model);
    }

    private Message systemMessage() {
        return new Message(
                "system",
                "Your name is " + name + ". " + personality
        );
    }

    public String chat(String userMessage) throws IOException, InterruptedException {
        List<Message> messages = List.of(
                systemMessage(),
                new Message("user", userMessage)
        );

        LMResponse response = client.send(messages);
        return response.getAnswer();
    }
}
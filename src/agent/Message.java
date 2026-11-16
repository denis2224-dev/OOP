package agent;

import java.util.Objects;

public class Message {
    private final String role;
    private final String content;

    public Message(String role, String content) {
        this.role = Objects.requireNonNull(role, "Role cannot be null");
        this.content = Objects.requireNonNull(content, "Content cannot be null");
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }
}
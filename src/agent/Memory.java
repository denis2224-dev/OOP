package agent;

import java.util.ArrayList;
import java.util.List;

public class Memory {
    private final int capacity;
    private final List<Message> messages = new ArrayList<>();

    private Memory(int capacity) {
        this.capacity = capacity;
    }

    public static Memory tier1() {
        return new Memory(2);
    }

    public static Memory tier2() {
        return new Memory(5);
    }

    public static Memory tier3() {
        return new Memory(10);
    }

    public boolean addExchange(String userText, String assistantText) {
        Message userMessage = new Message("user", userText);
        Message assistantMessage = new Message("assistant", assistantText);

        messages.add(userMessage);
        messages.add(assistantMessage);

        if (messages.size() > capacity * 2) {
            messages.subList(0, 2).clear();
            return true;
        }
        return false;
    }

    public List<Message> getMessages() {
        return List.copyOf(messages);
    }
}
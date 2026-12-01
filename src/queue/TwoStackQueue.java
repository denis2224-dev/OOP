package queue;

import java.util.ArrayList;
import java.util.Objects;

public final class TwoStackQueue<T> implements Queue<T> {
    private final ArrayList<T> incoming = new ArrayList<>();
    private final ArrayList<T> outgoing = new ArrayList<>();

    @Override
    public void enqueue(T item) {
        incoming.add(Objects.requireNonNull(item, "Queue item cannot be null"));
    }

    @Override
    public T dequeue() {
        if (outgoing.isEmpty()) {
            while (!incoming.isEmpty()) {
                outgoing.add(incoming.removeLast());
            }
        }
        return outgoing.removeLast();
    }

    @Override
    public int size() {
        return incoming.size() + outgoing.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }
}
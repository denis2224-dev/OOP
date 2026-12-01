package queue;

import java.util.NoSuchElementException;
import java.util.Objects;

public final class CircularQueue<T> implements Queue<T> {
    private final Object[] items;
    private int head;
    private int tail;
    private int size;

    public CircularQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive");
        }
        items = new Object[capacity];
    }

    @Override
    public void enqueue(T item) {
        Objects.requireNonNull(item, "Queue item cannot be null");
        if (isFull()) {
            throw new QueueFullException(items.length);
        }

        items[tail] = item;
        tail = (tail + 1) % items.length;
        size++;
    }

    @Override
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }

        @SuppressWarnings("unchecked")
        T item = (T) items[head];
        items[head] = null;
        head = (head + 1) % items.length;
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean isFull() {
        return size == items.length;
    }
}
package queue;

public interface Queue<T> {
    void enqueue(T item);

    T dequeue();

    int size();

    boolean isEmpty();

    default boolean isFull() {
        return false;
    }
}
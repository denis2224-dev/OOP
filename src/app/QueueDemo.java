// AI Help

package app;

import queue.CircularQueue;
import queue.LinkedQueue;
import queue.Queue;
import queue.QueueFullException;
import queue.TwoStackQueue;

import java.util.NoSuchElementException;

public class QueueDemo {
    public static void main(String[] args) {
        verifyFifo(new CircularQueue<>(2));
        verifyFifo(new LinkedQueue<>());
        verifyFifo(new TwoStackQueue<>());
        verifyCircularCapacity();
        System.out.println("All queue checks passed.");
    }

    private static void verifyFifo(Queue<Integer> queue) {
        check(queue.isEmpty() && queue.size() == 0, "New queue should be empty");

        queue.enqueue(10);
        queue.enqueue(20);
        check(queue.size() == 2, "Queue should contain two items");
        check(queue.dequeue() == 10, "Expected the first item");

        queue.enqueue(30);
        check(queue.dequeue() == 20, "Expected the old item before the new one");
        check(queue.dequeue() == 30, "Expected the new item last");
        check(queue.isEmpty() && queue.size() == 0, "Queue should be empty again");

        try {
            queue.dequeue();
            throw new AssertionError("Empty dequeue should throw");
        } catch (NoSuchElementException expected) {
            // Expected for an empty queue.
        }

        queue.enqueue(40);
        check(queue.dequeue() == 40 && queue.isEmpty(), "Queue should work after draining");
        System.out.println(queue.getClass().getSimpleName() + " FIFO passed.");
    }

    private static void verifyCircularCapacity() {
        Queue<Integer> queue = new CircularQueue<>(2);
        queue.enqueue(1);
        queue.enqueue(2);
        check(queue.isFull(), "Circular queue should be full");

        try {
            queue.enqueue(3);
            throw new AssertionError("Full enqueue should throw");
        } catch (QueueFullException expected) {
            // The overflowing enqueue must leave both original items in place.
        }

        check(queue.size() == 2, "Failed enqueue should preserve size");
        check(queue.dequeue() == 1, "Failed enqueue should preserve the first item");
        check(!queue.isFull(), "Dequeuing should free a slot");
        check(queue.dequeue() == 2, "Failed enqueue should preserve the second item");
        System.out.println("CircularQueue capacity passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
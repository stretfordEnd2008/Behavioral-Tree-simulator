package edu.kit.kastel.model;

import java.util.ArrayDeque;
import java.util.Deque;


/**
 * A queue for managing {@link FlushEvent} objects in a FIFO (first-in, first-out) order.
 * Provides methods to enqueue, poll, flush, and query the queue.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class FlushQueue {
    private final Deque<FlushEvent> flushQueue = new ArrayDeque<>();

    /**
     * Adds the specified {@link FlushEvent} to the end of the queue if it is not {@code null}.
     *
     * @param flushEvent the {@link FlushEvent} to be enqueued; ignored if {@code null}
     */
    public void enqueue(FlushEvent flushEvent) {
        if (flushEvent != null) {
            flushQueue.addLast(flushEvent);
        }
    }

    /**
     * Retrieves and removes the first {@link FlushEvent} from the queue,
     * or returns {@code null} if the queue is empty.
     *
     * @return the first {@link FlushEvent} in the queue, or {@code null} if empty
     */
    public FlushEvent poll() {
        return flushQueue.pollFirst();
    }

    /**
     * Checks whether the queue is empty.
     *
     * @return {@code true} if the queue contains no elements, {@code false} otherwise
     */
    public boolean isEmpty() {
        return flushQueue.isEmpty();
    }



    /**
     * Returns the number of {@link FlushEvent} objects currently in the queue.
     *
     * @return the size of the queue
     */
    public int size() {
        return flushQueue.size();
    }
}

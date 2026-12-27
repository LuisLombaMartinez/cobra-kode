package io.github.luislombamartinez.cobrakode.controllers.thinking;

import java.util.ArrayDeque;
import java.util.Queue;

/** First in, first out. */
public final class MeteredQueue<T> extends MeteredStructure {

    private final Queue<T> entries = new ArrayDeque<>();

    MeteredQueue(Meter meter) {
        super(meter);
    }

    public void add(T entry) {
        use();
        entryAdded();
        entries.add(entry);
    }

    /** @throws java.util.NoSuchElementException if the queue is empty */
    public T remove() {
        use();
        var entry = entries.remove();
        entryRemoved();
        return entry;
    }

    @Override
    public int size() {
        return entries.size();
    }
}

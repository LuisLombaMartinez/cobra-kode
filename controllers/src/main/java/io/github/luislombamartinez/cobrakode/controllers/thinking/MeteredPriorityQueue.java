package io.github.luislombamartinez.cobrakode.controllers.thinking;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

/** Smallest first. Equal entries come out in the order they went in, so searches are reproducible. */
public final class MeteredPriorityQueue<T> extends MeteredStructure {

    private record Entry<T>(T value, long arrival) {}

    private final Queue<Entry<T>> entries;
    private long arrivals;

    MeteredPriorityQueue(Meter meter, Comparator<? super T> order) {
        super(meter);
        this.entries = new PriorityQueue<>(
                Comparator.<Entry<T>, T>comparing(Entry::value, order).thenComparingLong(Entry::arrival));
    }

    public void add(T entry) {
        use();
        entryAdded();
        entries.add(new Entry<>(entry, arrivals++));
    }

    /** @throws java.util.NoSuchElementException if the queue is empty */
    public T remove() {
        use();
        var entry = entries.remove();
        entryRemoved();
        return entry.value();
    }

    @Override
    public int size() {
        return entries.size();
    }
}

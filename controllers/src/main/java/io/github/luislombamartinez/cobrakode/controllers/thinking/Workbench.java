package io.github.luislombamartinez.cobrakode.controllers.thinking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Where a controller gets its search structures, all counted against its thinking budget. Reading what is left is free,
 * and most controllers have no need to.
 */
public final class Workbench {

    private final Meter meter;
    private final List<MeteredStructure> discardedAfterTick = new ArrayList<>();

    public Workbench(Meter meter) {
        this.meter = Objects.requireNonNull(meter);
    }

    public <T> MeteredQueue<T> queue(Lifetime lifetime) {
        return keep(new MeteredQueue<>(meter), lifetime);
    }

    public <T> MeteredPriorityQueue<T> priorityQueue(Lifetime lifetime, Comparator<? super T> order) {
        return keep(new MeteredPriorityQueue<>(meter, order), lifetime);
    }

    public <K, V> MeteredMap<K, V> map(Lifetime lifetime) {
        return keep(new MeteredMap<>(meter), lifetime);
    }

    public <T> MeteredSet<T> set(Lifetime lifetime) {
        return keep(new MeteredSet<>(meter), lifetime);
    }

    public long remainingTime() {
        return meter.remainingTime();
    }

    public long remainingMemory() {
        return meter.remainingMemory();
    }

    /** Discards the structures made for this tick. */
    public void endTick() {
        discardedAfterTick.forEach(MeteredStructure::discard);
        discardedAfterTick.clear();
    }

    private <S extends MeteredStructure> S keep(S structure, Lifetime lifetime) {
        if (lifetime == Lifetime.TICK) {
            discardedAfterTick.add(structure);
        }
        return structure;
    }
}

package io.github.luislombamartinez.cobrakode.controllers.thinking;

/** A search structure whose every use costs time, and whose every entry costs memory. */
abstract sealed class MeteredStructure permits MeteredQueue, MeteredPriorityQueue, MeteredMap, MeteredSet {

    private final Meter meter;
    private boolean discarded;

    MeteredStructure(Meter meter) {
        this.meter = meter;
    }

    /** Free, because it only reads a counter. */
    public abstract int size();

    public final boolean isEmpty() {
        return size() == 0;
    }

    final void use() {
        if (discarded) {
            throw new IllegalStateException("This structure was discarded when its tick ended");
        }
        meter.spendTime();
    }

    final void entryAdded() {
        meter.holdEntry();
    }

    final void entryRemoved() {
        meter.releaseEntries(1);
    }

    final void discard() {
        meter.releaseEntries(size());
        discarded = true;
    }
}

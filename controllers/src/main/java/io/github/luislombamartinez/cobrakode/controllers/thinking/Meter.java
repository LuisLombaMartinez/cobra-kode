package io.github.luislombamartinez.cobrakode.controllers.thinking;

import java.util.Objects;

/** Counts one controller's use of its thinking budget. */
public final class Meter {

    private final Budget budget;
    private long timeUsed;
    private long memoryHeld;
    private long memoryPeak;

    public Meter(Budget budget) {
        this.budget = Objects.requireNonNull(budget);
    }

    /** Gives back the time, but not the memory still held. */
    public void startTick() {
        timeUsed = 0;
        memoryPeak = memoryHeld;
    }

    public void spendTime() {
        if (remainingTime() == 0) {
            throw new BudgetExceededException("time");
        }
        timeUsed++;
    }

    void holdEntry() {
        if (remainingMemory() == 0) {
            throw new BudgetExceededException("memory");
        }
        memoryHeld++;
        memoryPeak = Math.max(memoryPeak, memoryHeld);
    }

    void releaseEntries(long entries) {
        memoryHeld -= entries;
    }

    public long remainingTime() {
        return budget.time() - timeUsed;
    }

    public long remainingMemory() {
        return budget.memory() - memoryHeld;
    }

    public long timeUsed() {
        return timeUsed;
    }

    /** The most entries held at once during this tick. */
    public long memoryPeak() {
        return memoryPeak;
    }
}

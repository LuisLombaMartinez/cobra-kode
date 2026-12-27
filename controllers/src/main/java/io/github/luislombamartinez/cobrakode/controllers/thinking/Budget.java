package io.github.luislombamartinez.cobrakode.controllers.thinking;

/**
 * How much thinking a controller may do.
 *
 * @param time steps of work per tick: examining a cell, or using a search structure once
 * @param memory the most entries held at once, including those kept between ticks
 */
public record Budget(long time, long memory) {

    public static final Budget UNLIMITED = new Budget(Long.MAX_VALUE, Long.MAX_VALUE);

    public Budget {
        if (time < 0 || memory < 0) {
            throw new IllegalArgumentException("A budget can't be negative, got " + time + " and " + memory);
        }
    }
}

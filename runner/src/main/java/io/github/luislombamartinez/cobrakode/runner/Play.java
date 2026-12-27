package io.github.luislombamartinez.cobrakode.runner;

import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;

/** What a snake did in a tick, and the thinking behind it. */
public record Play(SnakeId snake, Direction move, Verdict verdict, long timeUsed, long memoryPeak) {

    public enum Verdict {
        ACCEPTED,
        /** The controller chose an illegal move, so the snake continued straight. */
        ILLEGAL_MOVE,
        /** The controller went over its thinking budget, so the snake continued straight. */
        OVER_BUDGET
    }
}

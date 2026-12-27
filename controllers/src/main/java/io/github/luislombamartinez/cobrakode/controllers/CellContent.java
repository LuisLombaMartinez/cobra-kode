package io.github.luislombamartinez.cobrakode.controllers;

public enum CellContent {
    FREE,
    APPLE,
    /** Any segment of a living snake, the viewer's own included. */
    SNAKE,
    CORPSE,
    /** Outside the arena. */
    WALL;

    /** Whether a head could enter the cell, as things stand now. */
    public boolean isSafe() {
        return this == FREE || this == APPLE;
    }
}

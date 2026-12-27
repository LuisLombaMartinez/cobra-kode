package io.github.luislombamartinez.cobrakode.engine;

/** Identifies a snake by its position in the line-up, starting at 0. */
public record SnakeId(int index) {

    public SnakeId {
        if (index < 0) {
            throw new IllegalArgumentException("A snake's index can't be negative, got " + index);
        }
    }
}

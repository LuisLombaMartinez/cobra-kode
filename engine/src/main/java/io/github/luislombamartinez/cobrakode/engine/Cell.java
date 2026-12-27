package io.github.luislombamartinez.cobrakode.engine;

/** A position in the grid. It may lie outside an arena, as when a head hits a wall. */
public record Cell(int x, int y) {

    public Cell next(Direction direction) {
        return new Cell(x + direction.dx(), y + direction.dy());
    }

    public int distanceTo(Cell other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}

package io.github.luislombamartinez.cobrakode.engine;

/** The grid of cells the snakes play on. */
public record Arena(int width, int height) {

    public Arena {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("An arena needs at least one cell, got " + width + "x" + height);
        }
    }

    public boolean contains(Cell cell) {
        return cell.x() >= 0 && cell.x() < width && cell.y() >= 0 && cell.y() < height;
    }
}

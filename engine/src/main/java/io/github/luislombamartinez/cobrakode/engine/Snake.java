package io.github.luislombamartinez.cobrakode.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A competitor in the arena.
 *
 * @param cells the head first and the tail last. After a wall collision the head lies outside the arena.
 * @param ticksSurvived the ticks this snake has got through without a KO
 */
public record Snake(SnakeId id, List<Cell> cells, Direction heading, boolean alive, int ticksSurvived) {

    public Snake {
        Objects.requireNonNull(id);
        Objects.requireNonNull(heading);
        cells = List.copyOf(cells);
        if (cells.isEmpty()) {
            throw new IllegalArgumentException("A snake needs at least a head");
        }
    }

    public Cell head() {
        return cells.getFirst();
    }

    /** Every segment behind the head. */
    public List<Cell> body() {
        return cells.subList(1, cells.size());
    }

    public int length() {
        return cells.size();
    }

    /** A snake can't reverse into its own neck, so only one that is just a head may turn around. */
    public boolean canMove(Direction direction) {
        return length() == 1 || direction != heading.opposite();
    }

    Snake moved(Direction direction, boolean grows) {
        var moved = new ArrayList<Cell>(cells.size() + 1);
        moved.add(head().next(direction));
        moved.addAll(grows ? cells : cells.subList(0, cells.size() - 1));
        return new Snake(id, moved, direction, alive, ticksSurvived);
    }

    Snake survivedTick() {
        return new Snake(id, cells, heading, true, ticksSurvived + 1);
    }

    Snake knockedOut() {
        return new Snake(id, cells, heading, false, ticksSurvived);
    }
}

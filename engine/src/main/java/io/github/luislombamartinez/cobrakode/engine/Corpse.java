package io.github.luislombamartinez.cobrakode.engine;

import java.util.Set;

/**
 * The obstacle a KO'd snake leaves in the arena.
 *
 * @param ticksLeft how many more ticks it will block its cells
 */
public record Corpse(SnakeId snake, Set<Cell> cells, int ticksLeft) {

    public Corpse {
        cells = Set.copyOf(cells);
    }

    Corpse aged() {
        return new Corpse(snake, cells, ticksLeft - 1);
    }
}

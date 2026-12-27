package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.thinking.Lifetime;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredMap;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import java.util.Optional;

/** Remembers how a search reached each cell, so the path can be followed back to its first move. */
final class Trail {

    private final Cell start;
    private final MeteredMap<Cell, Direction> arrivedBy;

    Trail(Cell start, Workbench workbench) {
        this.start = start;
        this.arrivedBy = workbench.map(Lifetime.TICK);
    }

    void record(Cell cell, Direction arrival) {
        arrivedBy.put(cell, arrival);
    }

    /** Empty if the destination is the start itself. */
    Optional<Direction> firstMoveTo(Cell destination) {
        Optional<Direction> move = Optional.empty();
        var cell = destination;
        while (!cell.equals(start)) {
            move = arrivedBy.get(cell);
            cell = cell.next(move.orElseThrow().opposite());
        }
        return move;
    }
}

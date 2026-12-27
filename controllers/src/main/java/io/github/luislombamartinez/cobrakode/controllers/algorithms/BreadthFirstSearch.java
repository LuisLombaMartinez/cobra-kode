package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.ArenaView;
import io.github.luislombamartinez.cobrakode.controllers.CellContent;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Lifetime;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredQueue;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredSet;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import java.util.Optional;

/** Explores in rings around the head. The first apple it meets is a nearest one, because every step costs the same. */
public final class BreadthFirstSearch implements PathSearch {

    @Override
    public Optional<Direction> firstMove(ArenaView view, Workbench workbench) {
        MeteredQueue<Cell> frontier = workbench.queue(Lifetime.TICK);
        MeteredSet<Cell> discovered = workbench.set(Lifetime.TICK);
        var trail = new Trail(view.head(), workbench);
        frontier.add(view.head());
        discovered.add(view.head());

        while (!frontier.isEmpty()) {
            var cell = frontier.remove();
            for (var direction : Direction.values()) {
                var neighbour = cell.next(direction);
                if (!discovered.add(neighbour)) {
                    continue;
                }
                var content = view.contentAt(neighbour);
                if (!content.isSafe()) {
                    continue;
                }
                trail.record(neighbour, direction);
                if (content == CellContent.APPLE) {
                    return trail.firstMoveTo(neighbour);
                }
                frontier.add(neighbour);
            }
        }
        return Optional.empty();
    }
}

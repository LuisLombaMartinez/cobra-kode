package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.ArenaView;
import io.github.luislombamartinez.cobrakode.controllers.Controller;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import java.util.Objects;

/**
 * Searches again on every tick and takes the first move of the path. With no path, it takes the first safe direction.
 * Controllers of this kind differ only in their search, so a race between them compares the algorithms.
 */
public final class PathfindingController implements Controller {

    private final PathSearch search;

    public PathfindingController(PathSearch search) {
        this.search = Objects.requireNonNull(search);
    }

    @Override
    public Direction decide(ArenaView view, Workbench workbench) {
        return search.firstMove(view, workbench).orElseGet(() -> firstSafeMove(view));
    }

    private static Direction firstSafeMove(ArenaView view) {
        for (var direction : Direction.values()) {
            if (view.canMove(direction) && view.contentAt(view.head().next(direction)).isSafe()) {
                return direction;
            }
        }
        return view.heading();
    }
}

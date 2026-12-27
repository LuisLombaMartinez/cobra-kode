package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.ArenaView;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import java.util.Optional;

/** Finds the way to the nearest apple, treating everything in the arena as if it stood still. */
@FunctionalInterface
public interface PathSearch {

    /** The first move of a shortest path, or empty if no apple can be reached. */
    Optional<Direction> firstMove(ArenaView view, Workbench workbench);
}

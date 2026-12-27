package io.github.luislombamartinez.cobrakode.controllers;

import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Direction;

/** The decision maker that chooses a snake's direction on each tick. Each snake has its own instance. */
@FunctionalInterface
public interface Controller {

    Direction decide(ArenaView view, Workbench workbench);
}

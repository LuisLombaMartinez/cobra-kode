package io.github.luislombamartinez.cobrakode.controllers;

import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import java.util.List;

/**
 * What a controller is allowed to see of the game. A snake knows itself and the rules for free, but looking at the arena
 * costs time.
 */
public interface ArenaView {

    Cell head();

    Direction heading();

    int length();

    GameRules rules();

    /** Whether the rules allow the move. A legal move can still end in a KO. */
    boolean canMove(Direction direction);

    /** Costs one step. */
    CellContent contentAt(Cell cell);

    /** In reading order. Costs one step per apple. */
    List<Cell> apples();

    /** The other living snakes, in line-up order. Costs one step per rival. */
    List<RivalView> rivals();
}

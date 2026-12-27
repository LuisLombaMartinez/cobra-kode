package io.github.luislombamartinez.cobrakode.runner;

import io.github.luislombamartinez.cobrakode.controllers.algorithms.ControllerType;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Budget;
import io.github.luislombamartinez.cobrakode.engine.Arena;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.engine.StartingLineUp;
import java.util.List;
import java.util.Objects;

/**
 * Everything that decides how a game goes. The same configuration always gives the same game.
 *
 * @param controllers one per snake, in line-up order
 */
public record GameConfiguration(
        Arena arena, List<ControllerType> controllers, int snakeLength, GameRules rules, Budget budget, long seed) {

    public GameConfiguration {
        Objects.requireNonNull(arena);
        Objects.requireNonNull(rules);
        Objects.requireNonNull(budget);
        controllers = List.copyOf(controllers);
    }

    StartingLineUp lineUp() {
        return new StartingLineUp(controllers.size(), snakeLength);
    }
}

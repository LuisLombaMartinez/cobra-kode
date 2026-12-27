package io.github.luislombamartinez.cobrakode.controllers;

import io.github.luislombamartinez.cobrakode.controllers.thinking.Budget;
import io.github.luislombamartinez.cobrakode.controllers.thinking.BudgetExceededException;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Meter;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;
import java.util.Objects;
import java.util.Optional;

/** Puts a controller in charge of a snake and holds it to its thinking budget. */
public final class Seat {

    private final SnakeId snake;
    private final Controller controller;
    private final GameRules rules;
    private final Meter meter;
    private final Workbench workbench;

    public Seat(SnakeId snake, Controller controller, GameRules rules, Budget budget) {
        this.snake = Objects.requireNonNull(snake);
        this.controller = Objects.requireNonNull(controller);
        this.rules = Objects.requireNonNull(rules);
        this.meter = new Meter(budget);
        this.workbench = new Workbench(meter);
    }

    public SnakeId snake() {
        return snake;
    }

    public Thought think(GameState state) {
        meter.startTick();
        var view = new MeteredArenaView(state, rules, state.snake(snake), meter);
        var choice = choose(view);
        workbench.endTick();
        return new Thought(choice, meter.timeUsed(), meter.memoryPeak());
    }

    private Optional<Direction> choose(ArenaView view) {
        try {
            return Optional.of(controller.decide(view, workbench));
        } catch (BudgetExceededException outOfBudget) {
            return Optional.empty();
        }
    }
}

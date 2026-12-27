package io.github.luislombamartinez.cobrakode.runner;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.GameEvent;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import java.util.ArrayList;
import java.util.List;

/** Checks what must hold in every state of every game. */
final class InvariantChecker implements GameObserver {

    @Override
    public void started(GameConfiguration configuration, GameState state) {
        check(state);
    }

    @Override
    public void ticked(GameState state, List<Play> plays, List<GameEvent> events) {
        check(state);
    }

    private static void check(GameState state) {
        var occupied = new ArrayList<Cell>(state.apples());
        state.livingSnakes().forEach(snake -> occupied.addAll(snake.cells()));

        assertThat(occupied).doesNotHaveDuplicates().allMatch(state.arena()::contains);
    }
}

package io.github.luislombamartinez.cobrakode.engine;

import java.util.List;

public record StepResult(GameState state, List<GameEvent> events) {

    public StepResult {
        events = List.copyOf(events);
    }
}

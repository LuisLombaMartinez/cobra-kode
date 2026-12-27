package io.github.luislombamartinez.cobrakode.runner;

import io.github.luislombamartinez.cobrakode.engine.GameEvent;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import java.util.List;

/** Follows a game without affecting it. Renderers are observers. */
public interface GameObserver {

    void started(GameConfiguration configuration, GameState state);

    /** @param plays one per snake that was alive when the tick began, in line-up order */
    void ticked(GameState state, List<Play> plays, List<GameEvent> events);
}

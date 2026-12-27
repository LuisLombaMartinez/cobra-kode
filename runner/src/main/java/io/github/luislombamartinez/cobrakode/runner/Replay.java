package io.github.luislombamartinez.cobrakode.runner;

import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** What it takes to reproduce a game: its configuration, seed included, and the moves of each tick. */
public record Replay(GameConfiguration configuration, List<Map<SnakeId, Direction>> moves) {

    public Replay {
        Objects.requireNonNull(configuration);
        moves = moves.stream().map(Map::copyOf).toList();
    }
}

package io.github.luislombamartinez.cobrakode.engine;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Everything there is to know about a game at one moment.
 *
 * @param snakes every snake in the line-up, KO'd ones included, ordered by index
 * @param outcome present once the game has ended
 */
public record GameState(
        Arena arena,
        int tick,
        List<Snake> snakes,
        List<Corpse> corpses,
        Set<Cell> apples,
        RandomSequence random,
        Optional<Outcome> outcome) {

    public GameState {
        Objects.requireNonNull(arena);
        Objects.requireNonNull(random);
        Objects.requireNonNull(outcome);
        snakes = List.copyOf(snakes);
        corpses = List.copyOf(corpses);
        apples = Set.copyOf(apples);
    }

    public Snake snake(SnakeId id) {
        return snakes.get(id.index());
    }

    public List<Snake> livingSnakes() {
        return snakes.stream().filter(Snake::alive).toList();
    }

    public boolean ended() {
        return outcome.isPresent();
    }

    GameState endedWith(Outcome result) {
        return new GameState(arena, tick, snakes, corpses, apples, random, Optional.of(result));
    }
}

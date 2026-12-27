package io.github.luislombamartinez.cobrakode.engine;

import java.util.Comparator;

/** How the winner is chosen once a game has ended. */
@FunctionalInterface
public interface WinCondition {

    Outcome decide(GameState finalState);

    /** The longest snake wins, even if it was KO'd. */
    static WinCondition length() {
        return best(Comparator.comparingInt(Snake::length));
    }

    /** The snake that lasted the most ticks wins, and length separates those that lasted equally. */
    static WinCondition survival() {
        return best(Comparator.comparingInt(Snake::ticksSurvived).thenComparingInt(Snake::length));
    }

    private static WinCondition best(Comparator<Snake> ranking) {
        return finalState -> {
            var best = finalState.snakes().stream().max(ranking).orElseThrow();
            return new Outcome(finalState.snakes().stream()
                    .filter(snake -> ranking.compare(snake, best) == 0)
                    .map(Snake::id)
                    .toList());
        };
    }
}

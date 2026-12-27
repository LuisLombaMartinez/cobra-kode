package io.github.luislombamartinez.cobrakode.engine;

import java.util.List;

/** How a game ended. More than one winner means a draw between them. */
public record Outcome(List<SnakeId> winners) {

    public Outcome {
        winners = List.copyOf(winners);
        if (winners.isEmpty()) {
            throw new IllegalArgumentException("A game has at least one winner");
        }
    }

    public boolean isDraw() {
        return winners.size() > 1;
    }
}

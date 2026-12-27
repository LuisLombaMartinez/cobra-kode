package io.github.luislombamartinez.cobrakode.engine;

import java.util.List;
import java.util.Objects;

/** The end conditions, any of which stops the game, and the win condition that then picks the winner. */
public record GameMode(List<EndCondition> endConditions, WinCondition winCondition) {

    public GameMode {
        endConditions = List.copyOf(endConditions);
        Objects.requireNonNull(winCondition);
        if (endConditions.isEmpty()) {
            throw new IllegalArgumentException("A game mode needs at least one end condition");
        }
    }

    public static GameMode standard(int tickLimit) {
        return new GameMode(
                List.of(EndCondition.allKnockedOut(), EndCondition.tickLimit(tickLimit)), WinCondition.length());
    }

    public static GameMode lastSnakeStanding(int tickLimit) {
        return new GameMode(
                List.of(EndCondition.lastSnakeStanding(), EndCondition.tickLimit(tickLimit)), WinCondition.survival());
    }

    boolean isOver(GameState state) {
        return endConditions.stream().anyMatch(condition -> condition.isMet(state));
    }
}

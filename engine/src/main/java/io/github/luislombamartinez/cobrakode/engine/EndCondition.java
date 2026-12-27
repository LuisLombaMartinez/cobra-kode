package io.github.luislombamartinez.cobrakode.engine;

/** What makes a game stop. */
@FunctionalInterface
public interface EndCondition {

    boolean isMet(GameState state);

    static EndCondition tickLimit(int ticks) {
        if (ticks < 1) {
            throw new IllegalArgumentException("The tick limit must be positive, got " + ticks);
        }
        return state -> state.tick() >= ticks;
    }

    /** A solo game has no rivals to outlast, so it goes on until its snake is KO'd. */
    static EndCondition lastSnakeStanding() {
        return state -> state.livingSnakes().size() <= (state.snakes().size() == 1 ? 0 : 1);
    }

    static EndCondition allKnockedOut() {
        return state -> state.livingSnakes().isEmpty();
    }
}

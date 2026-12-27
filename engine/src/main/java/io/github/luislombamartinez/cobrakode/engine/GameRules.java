package io.github.luislombamartinez.cobrakode.engine;

import java.util.Objects;

/**
 * The configurable rules of a game.
 *
 * @param apples how many apples the arena holds at once
 * @param corpseTicks how many ticks a corpse blocks its cells after the tick of the KO
 */
public record GameRules(int apples, int corpseTicks, GameMode mode) {

    public GameRules {
        Objects.requireNonNull(mode);
        if (apples < 1) {
            throw new IllegalArgumentException("A game needs at least one apple, got " + apples);
        }
        if (corpseTicks < 0) {
            throw new IllegalArgumentException("Corpse ticks can't be negative, got " + corpseTicks);
        }
    }
}

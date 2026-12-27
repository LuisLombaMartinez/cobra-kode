package io.github.luislombamartinez.cobrakode.runner;

/** Decides when the next tick happens. It sets the speed of a game but never its result. */
@FunctionalInterface
public interface Pacer {

    /** For running a game as fast as possible. */
    Pacer NONE = () -> {};

    void awaitNextTick();
}

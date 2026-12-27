package io.github.luislombamartinez.cobrakode.controllers.thinking;

/** How long a search structure is kept. */
public enum Lifetime {
    /** Discarded, and its memory given back, when the tick ends. */
    TICK,
    /** Kept between ticks, taking up memory until it is emptied. */
    GAME
}

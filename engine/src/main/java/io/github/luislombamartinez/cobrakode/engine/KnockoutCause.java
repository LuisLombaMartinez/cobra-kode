package io.github.luislombamartinez.cobrakode.engine;

public enum KnockoutCause {
    WALL,
    /** A living snake's body, its own included. */
    BODY,
    HEAD_TO_HEAD,
    CORPSE
}

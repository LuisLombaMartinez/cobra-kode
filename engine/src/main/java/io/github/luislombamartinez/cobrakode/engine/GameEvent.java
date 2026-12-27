package io.github.luislombamartinez.cobrakode.engine;

/** Something that happened during a tick. */
public sealed interface GameEvent {

    record AppleEaten(SnakeId snake, Cell cell) implements GameEvent {}

    record SnakeKnockedOut(SnakeId snake, KnockoutCause cause) implements GameEvent {}

    record AppleAppeared(Cell cell) implements GameEvent {}

    record GameEnded(Outcome outcome) implements GameEvent {}
}

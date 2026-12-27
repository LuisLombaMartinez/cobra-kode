package io.github.luislombamartinez.cobrakode.engine;

/** Thrown when a snake is asked to make a move the rules don't allow. */
public final class IllegalMoveException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    IllegalMoveException(Snake snake, Direction direction) {
        super("Snake " + snake.id().index() + " is heading " + snake.heading() + " and can't move " + direction);
    }
}

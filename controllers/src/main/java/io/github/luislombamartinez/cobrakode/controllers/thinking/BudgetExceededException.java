package io.github.luislombamartinez.cobrakode.controllers.thinking;

/** Stops a controller that has used up its thinking budget. Controllers aren't expected to catch it. */
public final class BudgetExceededException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    BudgetExceededException(String resource) {
        super("Out of " + resource);
    }
}

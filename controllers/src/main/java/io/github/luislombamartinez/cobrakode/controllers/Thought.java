package io.github.luislombamartinez.cobrakode.controllers;

import io.github.luislombamartinez.cobrakode.engine.Direction;
import java.util.Optional;

/**
 * What came of a controller's thinking in one tick.
 *
 * @param choice empty if the controller went over its budget
 */
public record Thought(Optional<Direction> choice, long timeUsed, long memoryPeak) {}

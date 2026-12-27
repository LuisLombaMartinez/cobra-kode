package io.github.luislombamartinez.cobrakode.controllers;

import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;

/** What a controller can see of another living snake at a glance. */
public record RivalView(Cell head, Direction heading, int length) {}

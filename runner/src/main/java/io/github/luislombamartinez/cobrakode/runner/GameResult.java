package io.github.luislombamartinez.cobrakode.runner;

import io.github.luislombamartinez.cobrakode.engine.GameState;

public record GameResult(GameState finalState, Replay replay) {}

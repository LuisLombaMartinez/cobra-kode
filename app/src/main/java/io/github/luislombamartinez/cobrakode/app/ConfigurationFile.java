package io.github.luislombamartinez.cobrakode.app;

import io.github.luislombamartinez.cobrakode.controllers.algorithms.ControllerType;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Budget;
import io.github.luislombamartinez.cobrakode.engine.Arena;
import io.github.luislombamartinez.cobrakode.engine.GameMode;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.runner.GameConfiguration;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * The JSON that configures a game, and the contract with whatever writes it. Anything left out takes its default, except
 * the seed, which is then picked at random.
 */
record ConfigurationFile(
        Long seed,
        List<ControllerType> snakes,
        ArenaSize arena,
        Integer snakeLength,
        Integer apples,
        Integer corpseTicks,
        Mode mode,
        Integer tickLimit,
        BudgetLimits budget,
        Output output) {

    enum Mode {
        @JsonProperty("standard")
        STANDARD,
        @JsonProperty("last-snake-standing")
        LAST_SNAKE_STANDING
    }

    record ArenaSize(int width, int height) {}

    /** A limit left out is unlimited. */
    record BudgetLimits(Long time, Long memory) {}

    /**
     * @param terminal whether to show the game live
     * @param tickMillis how long each tick stays on the terminal
     * @param file where to save every tick, or nothing to not save them
     */
    record Output(Boolean terminal, Integer tickMillis, String file) {

        Output {
            terminal = Objects.requireNonNullElse(terminal, true);
            tickMillis = Objects.requireNonNullElse(tickMillis, 100);
            if (tickMillis < 0) {
                throw new IllegalArgumentException("tickMillis can't be negative, got " + tickMillis);
            }
        }
    }

    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .build();

    /** Measured on the standard arena, where A* nearly always finishes within it and Dijkstra sometimes doesn't. */
    private static final BudgetLimits DEFAULT_BUDGET = new BudgetLimits(3_000L, 1_000L);

    /** Short enough to type again. */
    private static final long RANDOM_SEEDS = 1_000_000_000L;

    ConfigurationFile {
        seed = Objects.requireNonNullElseGet(seed, () -> RandomGenerator.getDefault().nextLong(RANDOM_SEEDS));
        snakes = Objects.requireNonNullElse(snakes, List.of(ControllerType.ASTAR, ControllerType.DIJKSTRA));
        arena = Objects.requireNonNullElse(arena, new ArenaSize(20, 20));
        snakeLength = Objects.requireNonNullElse(snakeLength, 3);
        apples = Objects.requireNonNullElse(apples, 1);
        corpseTicks = Objects.requireNonNullElse(corpseTicks, 1);
        mode = Objects.requireNonNullElse(mode, Mode.STANDARD);
        tickLimit = Objects.requireNonNullElse(tickLimit, 500);
        budget = Objects.requireNonNullElse(budget, DEFAULT_BUDGET);
        output = Objects.requireNonNullElse(output, new Output(null, null, null));
    }

    static ConfigurationFile parse(String json) {
        return JSON.readValue(json, ConfigurationFile.class);
    }

    GameConfiguration toGame() {
        var gameMode =
                switch (mode) {
                    case STANDARD -> GameMode.standard(tickLimit);
                    case LAST_SNAKE_STANDING -> GameMode.lastSnakeStanding(tickLimit);
                };
        return new GameConfiguration(
                new Arena(arena.width(), arena.height()),
                snakes,
                snakeLength,
                new GameRules(apples, corpseTicks, gameMode),
                new Budget(
                        Objects.requireNonNullElse(budget.time(), Long.MAX_VALUE),
                        Objects.requireNonNullElse(budget.memory(), Long.MAX_VALUE)),
                seed);
    }
}

package io.github.luislombamartinez.cobrakode.renderer.ascii;

import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.GameEvent;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.engine.KnockoutCause;
import io.github.luislombamartinez.cobrakode.engine.Outcome;
import io.github.luislombamartinez.cobrakode.engine.Snake;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;
import io.github.luislombamartinez.cobrakode.runner.GameConfiguration;
import io.github.luislombamartinez.cobrakode.runner.Play;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Draws a game as text. Each snake has a letter, uppercase for its head and lowercase for its body. An apple is {@code *}
 * and a corpse is {@code x}.
 */
final class AsciiRenderer {

    private final GameConfiguration configuration;

    AsciiRenderer(GameConfiguration configuration) {
        this.configuration = configuration;
    }

    String start(GameState state) {
        return "Tick 0 (seed " + configuration.seed() + ")\n" + arena(state) + snakes(state, List.of());
    }

    String tick(GameState state, List<Play> plays, List<GameEvent> events) {
        var news = new StringBuilder();
        plays.stream().filter(play -> play.verdict() != Play.Verdict.ACCEPTED).forEach(play -> news.append(
                        describe(play))
                .append('\n'));
        events.stream()
                .filter(event -> !(event instanceof GameEvent.AppleAppeared))
                .forEach(event -> news.append(describe(event)).append('\n'));
        return "Tick " + state.tick() + "\n" + arena(state) + snakes(state, plays) + news;
    }

    private static String arena(GameState state) {
        int width = state.arena().width();
        int height = state.arena().height();
        var canvas = new char[height][width];
        for (var row : canvas) {
            Arrays.fill(row, '.');
        }
        state.corpses().forEach(corpse -> corpse.cells().forEach(cell -> draw(canvas, cell, 'x')));
        state.apples().forEach(cell -> draw(canvas, cell, '*'));
        for (var snake : state.livingSnakes()) {
            snake.body().forEach(cell -> draw(canvas, cell, Character.toLowerCase(letter(snake.id()))));
            draw(canvas, snake.head(), letter(snake.id()));
        }

        var border = "+" + "-".repeat(width) + "+\n";
        var drawing = new StringBuilder(border);
        for (var row : canvas) {
            drawing.append('|').append(row).append("|\n");
        }
        return drawing.append(border).toString();
    }

    private static void draw(char[][] canvas, Cell cell, char symbol) {
        canvas[cell.y()][cell.x()] = symbol;
    }

    private String snakes(GameState state, List<Play> plays) {
        return state.snakes().stream()
                .map(snake -> describe(snake, plays) + "\n")
                .collect(Collectors.joining());
    }

    private String describe(Snake snake, List<Play> plays) {
        var line = "%c %-8s length %d".formatted(letter(snake.id()), controllerOf(snake.id()), snake.length());
        var thinking = plays.stream()
                .filter(play -> play.snake().equals(snake.id()))
                .map(play -> ", time %d, memory %d".formatted(play.timeUsed(), play.memoryPeak()))
                .collect(Collectors.joining());
        return line + thinking + (snake.alive() ? "" : ", KO");
    }

    private static String describe(Play play) {
        return "> " + letter(play.snake())
                + switch (play.verdict()) {
                    case ACCEPTED -> " moves";
                    case ILLEGAL_MOVE -> " chose an illegal move and continues straight";
                    case OVER_BUDGET -> " ran out of thinking budget and continues straight";
                };
    }

    private String describe(GameEvent event) {
        return "> "
                + switch (event) {
                    case GameEvent.AppleEaten(var snake, _) -> letter(snake) + " eats an apple";
                    case GameEvent.SnakeKnockedOut(var snake, var cause) -> letter(snake) + " is KO'd: " + describe(cause);
                    case GameEvent.AppleAppeared(var cell) -> "an apple appears at " + cell.x() + "," + cell.y();
                    case GameEvent.GameEnded(var outcome) -> describe(outcome);
                };
    }

    private static String describe(KnockoutCause cause) {
        return switch (cause) {
            case WALL -> "wall collision";
            case BODY -> "body collision";
            case HEAD_TO_HEAD -> "head to head";
            case CORPSE -> "hit a corpse";
        };
    }

    private String describe(Outcome outcome) {
        var winners = outcome.winners().stream()
                .map(id -> letter(id) + " (" + controllerOf(id) + ")")
                .collect(Collectors.joining(" and "));
        return outcome.isDraw() ? "Draw between " + winners : winners + " wins";
    }

    private String controllerOf(SnakeId id) {
        return configuration.controllers().get(id.index()).name().toLowerCase(Locale.ROOT);
    }

    private static char letter(SnakeId id) {
        return (char) ('A' + id.index());
    }
}

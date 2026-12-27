package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.luislombamartinez.cobrakode.controllers.Seat;
import io.github.luislombamartinez.cobrakode.controllers.Thought;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Budget;
import io.github.luislombamartinez.cobrakode.engine.Arena;
import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.GameMode;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.engine.RandomSequence;
import io.github.luislombamartinez.cobrakode.engine.Snake;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PathSearchTest {

    private static final GameRules RULES = new GameRules(1, 1, GameMode.standard(100));

    @ParameterizedTest
    @EnumSource(names = "RANDOM", mode = EnumSource.Mode.EXCLUDE)
    void goesAroundObstacles(ControllerType type) {
        // The way right is blocked and the detour above is a dead end, so the only path starts downwards.
        var state = parse("""
                .....
                .###.
                .H.#*
                ...#.
                .....
                """, Direction.DOWN);

        var steps = stepsToApple(type, state);

        assertThat(steps).isEqualTo(7);
    }

    @ParameterizedTest
    @EnumSource(names = "RANDOM", mode = EnumSource.Mode.EXCLUDE)
    void withNoPathTakesASafeMove(ControllerType type) {
        var state = parse("""
                .....
                ..H#*
                ...##
                """, Direction.UP);

        assertThat(think(type, state).choice()).contains(Direction.UP);
    }

    @ParameterizedTest
    @EnumSource
    void withNoSafeMoveContinuesStraight(ControllerType type) {
        var state = parse("""
                .#.
                #H#
                .#*
                """, Direction.LEFT);

        assertThat(think(type, state).choice()).contains(Direction.LEFT);
    }

    @Test
    void withEqualStepCostsDijkstraExploresLikeBreadthFirstSearch() {
        var state = parse("""
                .........
                .........
                .........
                ....H....
                .........
                .........
                ........*
                """, Direction.UP);

        var dijkstra = think(ControllerType.DIJKSTRA, state);
        var breadthFirst = think(ControllerType.BFS, state);

        assertThat(stepsToApple(ControllerType.DIJKSTRA, state)).isEqualTo(stepsToApple(ControllerType.BFS, state));
        assertThat(dijkstra.memoryPeak()).isBetween(breadthFirst.memoryPeak() / 2, breadthFirst.memoryPeak() * 2);
    }

    @Test
    void aStarThinksFarLessThanDijkstraInTheOpen() {
        var state = parse("""
                ...........
                ...........
                ...........
                ...........
                ...........
                .....H...*.
                ...........
                ...........
                ...........
                ...........
                ...........
                """, Direction.UP);

        assertThat(think(ControllerType.ASTAR, state).timeUsed())
                .isLessThan(think(ControllerType.DIJKSTRA, state).timeUsed() / 3);
    }

    private static Thought think(ControllerType type, GameState state) {
        return new Seat(new SnakeId(0), type.create(new RandomSequence(1)), RULES, Budget.UNLIMITED).think(state);
    }

    /** Walks a snake that is just a head, so that it never gets in its own way. */
    private static int stepsToApple(ControllerType type, GameState state) {
        int steps = 0;
        while (!state.apples().contains(state.snakes().getFirst().head())) {
            var direction = think(type, state).choice().orElseThrow();
            state = withHeadAt(state.snakes().getFirst().head().next(direction), direction, state);
            steps++;
            assertThat(steps).isLessThan(50);
        }
        return steps;
    }

    private static GameState withHeadAt(Cell head, Direction heading, GameState state) {
        var snakes = new ArrayList<>(state.snakes());
        snakes.set(0, new Snake(new SnakeId(0), List.of(head), heading, true, 0));
        return new GameState(
                state.arena(), 0, snakes, List.of(), state.apples(), state.random(), Optional.empty());
    }

    /** H is the snake, * the apple, and # the body of a rival. */
    private static GameState parse(String drawing, Direction heading) {
        var lines = drawing.lines().toList();
        var obstacles = new ArrayList<Cell>();
        Cell head = null;
        Cell apple = null;
        for (int y = 0; y < lines.size(); y++) {
            for (int x = 0; x < lines.get(y).length(); x++) {
                switch (lines.get(y).charAt(x)) {
                    case 'H' -> head = new Cell(x, y);
                    case '*' -> apple = new Cell(x, y);
                    case '#' -> obstacles.add(new Cell(x, y));
                    default -> {}
                }
            }
        }
        var snakes = new ArrayList<Snake>();
        snakes.add(new Snake(new SnakeId(0), List.of(head), heading, true, 0));
        if (!obstacles.isEmpty()) {
            snakes.add(new Snake(new SnakeId(1), obstacles, Direction.UP, true, 0));
        }
        return new GameState(
                new Arena(lines.getFirst().length(), lines.size()),
                0,
                snakes,
                List.of(),
                Set.of(apple),
                new RandomSequence(1),
                Optional.empty());
    }
}

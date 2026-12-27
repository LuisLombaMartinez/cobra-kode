package io.github.luislombamartinez.cobrakode.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashSet;
import org.junit.jupiter.api.Test;

class StartTest {

    private final Engine engine = new Engine(new GameRules(3, 1, GameMode.standard(100)));

    @Test
    void oppositeSnakesStartInSymmetricPositions() {
        var arena = new Arena(20, 20);
        var snakes = engine.start(arena, new StartingLineUp(4, 3), 1).snakes();

        for (var pair : new int[][] {{0, 1}, {2, 3}}) {
            var first = snakes.get(pair[0]);
            var rotated = snakes.get(pair[1]).cells().stream()
                    .map(cell -> new Cell(19 - cell.x(), 19 - cell.y()))
                    .toList();
            assertThat(first.cells()).isEqualTo(rotated);
        }
    }

    @Test
    void nothingOverlapsAtTheStart() {
        for (int seed = 0; seed < 200; seed++) {
            var state = engine.start(new Arena(8, 4), new StartingLineUp(4, 3), seed);
            var cells = new HashSet<>(state.apples());
            state.snakes().forEach(snake -> cells.addAll(snake.cells()));

            assertThat(cells).hasSize(3 + 4 * 3);
        }
    }

    @Test
    void theSeedDecidesWhereApplesAppear() {
        var arena = new Arena(20, 20);
        var lineUp = new StartingLineUp(2, 3);

        assertThat(engine.start(arena, lineUp, 7)).isEqualTo(engine.start(arena, lineUp, 7));
        assertThat(engine.start(arena, lineUp, 7).apples())
                .isNotEqualTo(engine.start(arena, lineUp, 8).apples());
    }

    @Test
    void snakesMustFit() {
        assertThatThrownBy(() -> engine.start(new Arena(7, 7), new StartingLineUp(2, 3), 1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

package io.github.luislombamartinez.cobrakode.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GameModeTest {

    @Test
    void theStandardGameGoesOnWhileAnySnakeIsAlive() {
        var mode = GameMode.standard(100);

        assertThat(mode.isOver(state(50, snake(0, 3, true, 50), snake(1, 3, false, 9)))).isFalse();
        assertThat(mode.isOver(state(50, snake(0, 3, false, 49), snake(1, 3, false, 9)))).isTrue();
        assertThat(mode.isOver(state(100, snake(0, 3, true, 100), snake(1, 3, true, 100)))).isTrue();
    }

    @Test
    void lastSnakeStandingEndsWithOneSnakeLeft() {
        var mode = GameMode.lastSnakeStanding(100);

        assertThat(mode.isOver(state(50, snake(0, 3, true, 50), snake(1, 3, true, 50)))).isFalse();
        assertThat(mode.isOver(state(50, snake(0, 3, true, 50), snake(1, 3, false, 9)))).isTrue();
    }

    @Test
    void aSoloSnakeKeepsPlayingInLastSnakeStanding() {
        var mode = GameMode.lastSnakeStanding(100);

        assertThat(mode.isOver(state(50, snake(0, 3, true, 50)))).isFalse();
        assertThat(mode.isOver(state(50, snake(0, 3, false, 49)))).isTrue();
    }

    @Test
    void lengthWinsEvenAfterAKnockout() {
        var outcome = WinCondition.length().decide(state(50, snake(0, 3, true, 50), snake(1, 7, false, 9)));

        assertThat(outcome.winners()).containsExactly(new SnakeId(1));
    }

    @Test
    void equalLengthsAreADraw() {
        var outcome = WinCondition.length()
                .decide(state(50, snake(0, 5, true, 50), snake(1, 5, false, 9), snake(2, 4, true, 50)));

        assertThat(outcome.isDraw()).isTrue();
        assertThat(outcome.winners()).containsExactly(new SnakeId(0), new SnakeId(1));
    }

    @Test
    void survivalIsDecidedByTicksAndThenLength() {
        var byTicks = WinCondition.survival().decide(state(50, snake(0, 3, true, 50), snake(1, 9, false, 9)));
        var byLength = WinCondition.survival().decide(state(50, snake(0, 3, false, 49), snake(1, 4, false, 49)));

        assertThat(byTicks.winners()).containsExactly(new SnakeId(0));
        assertThat(byLength.winners()).containsExactly(new SnakeId(1));
    }

    private static GameState state(int tick, Snake... snakes) {
        return new GameState(
                new Arena(20, 20),
                tick,
                List.of(snakes),
                List.of(),
                Set.of(),
                new RandomSequence(1),
                Optional.empty());
    }

    private static Snake snake(int index, int length, boolean alive, int ticksSurvived) {
        var cells = new ArrayList<Cell>();
        for (int x = length; x > 0; x--) {
            cells.add(new Cell(x, index));
        }
        return new Snake(new SnakeId(index), cells, Direction.RIGHT, alive, ticksSurvived);
    }
}

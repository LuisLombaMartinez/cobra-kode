package io.github.luislombamartinez.cobrakode.engine;

import static io.github.luislombamartinez.cobrakode.engine.Direction.DOWN;
import static io.github.luislombamartinez.cobrakode.engine.Direction.LEFT;
import static io.github.luislombamartinez.cobrakode.engine.Direction.RIGHT;
import static io.github.luislombamartinez.cobrakode.engine.Direction.UP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EngineTest {

    private static final Arena ARENA = new Arena(10, 10);
    private static final Cell FAR_APPLE = new Cell(9, 9);

    private final Engine engine = engineWithCorpseTicks(1);

    @Nested
    class Moving {

        @Test
        void theTailFollowsTheHead() {
            var result = step(state(snake(0, RIGHT, at(3, 3), at(2, 3), at(1, 3))), RIGHT);

            assertThat(result.state().snakes().getFirst().cells()).containsExactly(at(4, 3), at(3, 3), at(2, 3));
            assertThat(result.state().tick()).isEqualTo(1);
            assertThat(result.events()).isEmpty();
        }

        @Test
        void reversingIsIllegal() {
            var state = state(snake(0, RIGHT, at(3, 3), at(2, 3)));

            assertThatThrownBy(() -> step(state, LEFT)).isInstanceOf(IllegalMoveException.class);
        }

        @Test
        void aSnakeThatIsOnlyAHeadMayReverse() {
            var result = step(state(snake(0, RIGHT, at(3, 3))), LEFT);

            assertThat(result.state().snakes().getFirst().cells()).containsExactly(at(2, 3));
        }

        @Test
        void everyLivingSnakeNeedsAMove() {
            var state = state(snake(0, RIGHT, at(3, 3)), snake(1, RIGHT, at(3, 5)));

            assertThatThrownBy(() -> step(state, RIGHT)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void anEndedGameCannotContinue() {
            var ended = step(state(snake(0, UP, at(0, 0))), UP).state();

            assertThatThrownBy(() -> engine.step(ended, Map.of())).isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    class Eating {

        @Test
        void aSnakeGrowsInTheSameTickAndAnotherAppleAppears() {
            var result = step(state(Set.of(at(4, 3)), snake(0, RIGHT, at(3, 3), at(2, 3))), RIGHT);

            assertThat(result.state().snakes().getFirst().cells()).containsExactly(at(4, 3), at(3, 3), at(2, 3));
            assertThat(result.events()).contains(new GameEvent.AppleEaten(new SnakeId(0), at(4, 3)));
            assertThat(result.state().apples()).hasSize(1).doesNotContain(at(4, 3), at(3, 3), at(2, 3));
        }

        @Test
        void noAppleAppearsWhileTheArenaIsFull() {
            var rules = new GameRules(1, 0, GameMode.standard(100));
            var state = new GameState(
                    new Arena(2, 1),
                    0,
                    List.of(snake(0, RIGHT, at(0, 0))),
                    List.of(),
                    Set.of(at(1, 0)),
                    new RandomSequence(1),
                    Optional.empty());

            var full = new Engine(rules).step(state, moves(RIGHT)).state();

            assertThat(full.snakes().getFirst().length()).isEqualTo(2);
            assertThat(full.apples()).isEmpty();
        }
    }

    @Nested
    class Colliding {

        @Test
        void leavingTheArenaIsAWallCollision() {
            var result = step(state(snake(0, UP, at(3, 0), at(3, 1))), UP);

            assertThat(causes(result)).containsExactly(Map.entry(new SnakeId(0), KnockoutCause.WALL));
        }

        @Test
        void hittingARivalsBodyLeavesTheRivalUnharmed() {
            var result = step(
                    state(
                            snake(0, UP, at(3, 4), at(3, 5)),
                            snake(1, RIGHT, at(4, 3), at(3, 3), at(2, 3), at(1, 3))),
                    UP,
                    RIGHT);

            assertThat(causes(result)).containsExactly(Map.entry(new SnakeId(0), KnockoutCause.BODY));
        }

        @Test
        void hittingItsOwnBody() {
            var coiled = snake(0, UP, at(3, 3), at(3, 4), at(4, 4), at(4, 3), at(4, 2), at(4, 1));

            assertThat(causes(step(state(coiled), RIGHT)))
                    .containsExactly(Map.entry(new SnakeId(0), KnockoutCause.BODY));
        }

        @Test
        void theCellATailIsLeavingIsSafe() {
            var result = step(
                    state(snake(0, UP, at(3, 4), at(3, 5)), snake(1, RIGHT, at(4, 3), at(3, 3))), UP, RIGHT);

            assertThat(causes(result)).isEmpty();
        }

        @Test
        void theTailStaysPutWhenItsSnakeEats() {
            var result = step(
                    state(Set.of(at(5, 3)), snake(0, UP, at(3, 4), at(3, 5)), snake(1, RIGHT, at(4, 3), at(3, 3))),
                    UP,
                    RIGHT);

            assertThat(causes(result)).containsExactly(Map.entry(new SnakeId(0), KnockoutCause.BODY));
        }

        @Test
        void meetingInACellKnocksOutEverySnakeWhateverItsLength() {
            var result = step(
                    state(snake(0, RIGHT, at(3, 3), at(2, 3), at(1, 3)), snake(1, LEFT, at(5, 3))), RIGHT, LEFT);

            assertThat(causes(result))
                    .containsOnlyKeys(new SnakeId(0), new SnakeId(1))
                    .containsValue(KnockoutCause.HEAD_TO_HEAD);
        }

        @Test
        void swappingCellsIsAlsoHeadToHead() {
            var result = step(state(snake(0, RIGHT, at(3, 3)), snake(1, LEFT, at(4, 3))), RIGHT, LEFT);

            assertThat(causes(result))
                    .isEqualTo(Map.of(
                            new SnakeId(0), KnockoutCause.HEAD_TO_HEAD, new SnakeId(1), KnockoutCause.HEAD_TO_HEAD));
        }

        @Test
        @DisplayName("snakes that meet on an apple reach it, but it costs them a KO")
        void meetingOnAnApple() {
            var result = step(
                    state(Set.of(at(4, 3)), snake(0, RIGHT, at(3, 3), at(2, 3)), snake(1, LEFT, at(5, 3), at(6, 3))),
                    RIGHT,
                    LEFT);

            assertThat(causes(result)).hasSize(2);
            assertThat(result.state().snakes()).allSatisfy(snake -> {
                assertThat(snake.length()).isEqualTo(3);
                assertThat(snake.alive()).isFalse();
            });
        }
    }

    @Nested
    class Corpses {

        // Snake 0 hits the top wall at x=3. Snake 1 then passes through the cells it left behind.
        private final Snake doomed = snake(0, UP, at(3, 0), at(3, 1), at(3, 2));

        @Test
        void blockTheirCellsForOneMoreTickByDefault() {
            var afterKnockout = step(state(doomed, snake(1, RIGHT, at(1, 1))), UP, RIGHT).state();
            assertThat(afterKnockout.corpses()).hasSize(1);

            var next = engine.step(afterKnockout, Map.of(new SnakeId(1), RIGHT));

            assertThat(causes(next)).containsExactly(Map.entry(new SnakeId(1), KnockoutCause.CORPSE));
        }

        @Test
        void disappearAfterwards() {
            var afterKnockout = step(state(doomed, snake(1, RIGHT, at(0, 1))), UP, RIGHT).state();

            var next = engine.step(afterKnockout, Map.of(new SnakeId(1), RIGHT)).state();

            assertThat(next.corpses()).isEmpty();
            assertThat(causes(engine.step(next, Map.of(new SnakeId(1), RIGHT)))).isEmpty();
        }

        @Test
        void neverAppearWhenConfiguredToLastNoTicks() {
            var result = engineWithCorpseTicks(0).step(state(doomed), moves(UP));

            assertThat(result.state().corpses()).isEmpty();
        }

        @Test
        void lastAsLongAsConfigured() {
            var lasting = engineWithCorpseTicks(3);
            var state = lasting.step(state(doomed, snake(1, RIGHT, at(1, 8))), moves(UP, RIGHT)).state();

            for (int tick = 0; tick < 2; tick++) {
                state = lasting.step(state, Map.of(new SnakeId(1), RIGHT)).state();
                assertThat(state.corpses()).hasSize(1);
            }
            assertThat(lasting.step(state, Map.of(new SnakeId(1), RIGHT)).state().corpses())
                    .isEmpty();
        }
    }

    private StepResult step(GameState state, Direction... directions) {
        return engine.step(state, moves(directions));
    }

    private static Engine engineWithCorpseTicks(int ticks) {
        return new Engine(new GameRules(1, ticks, GameMode.standard(100)));
    }

    private static Map<SnakeId, Direction> moves(Direction... directions) {
        var moves = new HashMap<SnakeId, Direction>();
        for (int index = 0; index < directions.length; index++) {
            moves.put(new SnakeId(index), directions[index]);
        }
        return moves;
    }

    private static GameState state(Snake... snakes) {
        return state(Set.of(FAR_APPLE), snakes);
    }

    private static GameState state(Set<Cell> apples, Snake... snakes) {
        return new GameState(
                ARENA, 0, List.of(snakes), List.of(), apples, new RandomSequence(1), Optional.empty());
    }

    private static Snake snake(int index, Direction heading, Cell... cells) {
        return new Snake(new SnakeId(index), List.of(cells), heading, true, 0);
    }

    private static Cell at(int x, int y) {
        return new Cell(x, y);
    }

    private static Map<SnakeId, KnockoutCause> causes(StepResult result) {
        var causes = new HashMap<SnakeId, KnockoutCause>();
        for (var event : result.events()) {
            if (event instanceof GameEvent.SnakeKnockedOut(var snake, var cause)) {
                causes.put(snake, cause);
            }
        }
        return causes;
    }
}

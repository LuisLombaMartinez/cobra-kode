package io.github.luislombamartinez.cobrakode.runner;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.luislombamartinez.cobrakode.controllers.Controller;
import io.github.luislombamartinez.cobrakode.controllers.Seat;
import io.github.luislombamartinez.cobrakode.controllers.algorithms.ControllerType;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Budget;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Lifetime;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredQueue;
import io.github.luislombamartinez.cobrakode.engine.Arena;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.Engine;
import io.github.luislombamartinez.cobrakode.engine.GameMode;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;
import io.github.luislombamartinez.cobrakode.engine.StartingLineUp;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GameRunnerTest {

    private static final int SEEDS = 25;
    private static final GameRules RULES = new GameRules(1, 1, GameMode.standard(200));
    private static final List<ControllerType> EVERYONE = List.of(ControllerType.values());

    private final GameRunner runner = new GameRunner(Pacer.NONE);

    @Test
    void theSameConfigurationGivesTheSameGame() {
        for (int seed = 0; seed < SEEDS; seed++) {
            assertThat(runner.run(game(seed, EVERYONE), List.of())).isEqualTo(runner.run(game(seed, EVERYONE), List.of()));
        }
    }

    @Test
    void aReplayReproducesTheGame() {
        for (int seed = 0; seed < SEEDS; seed++) {
            var result = runner.run(game(seed, EVERYONE), List.of());

            assertThat(GameRunner.replay(result.replay())).isEqualTo(result.finalState());
        }
    }

    @Test
    void livingSnakesNeverOverlapOrLeaveTheArena() {
        for (int seed = 0; seed < SEEDS; seed++) {
            runner.run(game(seed, EVERYONE), List.of(new InvariantChecker()));
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3})
    void aBudgetTooSmallToThinkSendsEverySnakeStraightIntoTheWall(long seed) {
        var configuration = new GameConfiguration(
                new Arena(20, 20), EVERYONE, 3, RULES, new Budget(0, 0), seed);

        var result = runner.run(configuration, List.of());

        assertThat(result.finalState().livingSnakes()).isEmpty();
        assertThat(result.replay().moves()).allSatisfy(moves -> assertThat(moves.values())
                .isSubsetOf(Direction.LEFT, Direction.RIGHT));
    }

    @Test
    void anIllegalMoveIsRejectedAndTheSnakeContinuesStraight() {
        assertThat(playOf((view, workbench) -> view.heading().opposite(), Budget.UNLIMITED))
                .satisfies(play -> {
                    assertThat(play.verdict()).isEqualTo(Play.Verdict.ILLEGAL_MOVE);
                    assertThat(play.move()).isEqualTo(Direction.RIGHT);
                });
    }

    @Test
    void aControllerThatNeverStopsThinkingIsStopped() {
        Controller endless = (view, workbench) -> {
            MeteredQueue<Integer> queue = workbench.queue(Lifetime.TICK);
            while (true) {
                queue.add(1);
                queue.remove();
            }
        };

        assertThat(playOf(endless, new Budget(1_000, 10))).satisfies(play -> {
            assertThat(play.verdict()).isEqualTo(Play.Verdict.OVER_BUDGET);
            assertThat(play.move()).isEqualTo(Direction.RIGHT);
            assertThat(play.timeUsed()).isEqualTo(1_000);
        });
    }

    private static Play playOf(Controller controller, Budget budget) {
        var state = new Engine(RULES).start(new Arena(20, 20), new StartingLineUp(1, 3), 1);
        var seat = new Seat(new SnakeId(0), controller, RULES, budget);
        return GameRunner.plays(state, List.of(seat)).getFirst();
    }

    private static GameConfiguration game(long seed, List<ControllerType> controllers) {
        return new GameConfiguration(new Arena(16, 12), controllers, 3, RULES, new Budget(1_500, 1_000), seed);
    }
}

package io.github.luislombamartinez.cobrakode.runner;

import io.github.luislombamartinez.cobrakode.controllers.Seat;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.Engine;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.engine.RandomSequence;
import io.github.luislombamartinez.cobrakode.engine.SnakeId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Drives a game from its first tick to its end, asking the controllers for their moves. */
public final class GameRunner {

    private final Pacer pacer;

    public GameRunner(Pacer pacer) {
        this.pacer = Objects.requireNonNull(pacer);
    }

    public GameResult run(GameConfiguration configuration, List<? extends GameObserver> observers) {
        var engine = new Engine(configuration.rules());
        var seats = seats(configuration);
        var state = engine.start(configuration.arena(), configuration.lineUp(), configuration.seed());
        var moves = new ArrayList<Map<SnakeId, Direction>>();
        for (var observer : observers) {
            observer.started(configuration, state);
        }

        while (!state.ended()) {
            pacer.awaitNextTick();
            var plays = plays(state, seats);
            var tickMoves = new HashMap<SnakeId, Direction>();
            plays.forEach(play -> tickMoves.put(play.snake(), play.move()));
            moves.add(tickMoves);

            var result = engine.step(state, tickMoves);
            state = result.state();
            for (var observer : observers) {
                observer.ticked(state, plays, result.events());
            }
        }
        return new GameResult(state, new Replay(configuration, moves));
    }

    /** Plays the recorded moves without asking any controller. */
    public static GameState replay(Replay replay) {
        var configuration = replay.configuration();
        var engine = new Engine(configuration.rules());
        var state = engine.start(configuration.arena(), configuration.lineUp(), configuration.seed());
        for (var moves : replay.moves()) {
            state = engine.step(state, moves).state();
        }
        return state;
    }

    private static List<Seat> seats(GameConfiguration configuration) {
        var seats = new ArrayList<Seat>();
        for (int index = 0; index < configuration.controllers().size(); index++) {
            var random = RandomSequence.derived(configuration.seed(), index);
            var controller = configuration.controllers().get(index).create(random);
            seats.add(new Seat(new SnakeId(index), controller, configuration.rules(), configuration.budget()));
        }
        return seats;
    }

    static List<Play> plays(GameState state, List<Seat> seats) {
        return seats.stream()
                .filter(seat -> state.snake(seat.snake()).alive())
                .map(seat -> play(state, seat))
                .toList();
    }

    private static Play play(GameState state, Seat seat) {
        var snake = state.snake(seat.snake());
        var thought = seat.think(state);
        var verdict = thought.choice()
                .map(choice -> snake.canMove(choice) ? Play.Verdict.ACCEPTED : Play.Verdict.ILLEGAL_MOVE)
                .orElse(Play.Verdict.OVER_BUDGET);
        var move = verdict == Play.Verdict.ACCEPTED ? thought.choice().orElseThrow() : snake.heading();
        return new Play(snake.id(), move, verdict, thought.timeUsed(), thought.memoryPeak());
    }
}

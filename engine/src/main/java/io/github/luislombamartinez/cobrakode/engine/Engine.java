package io.github.luislombamartinez.cobrakode.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Applies the rules of the game. It is pure: the same state and moves always give the same result. */
public final class Engine {

    private final GameRules rules;

    public Engine(GameRules rules) {
        this.rules = Objects.requireNonNull(rules);
    }

    public GameState start(Arena arena, StartingLineUp lineUp, long seed) {
        var empty = new GameState(
                arena,
                0,
                lineUp.placeIn(arena),
                List.of(),
                Set.of(),
                new RandomSequence(seed),
                Optional.empty());
        return withApplesRefilled(empty, new ArrayList<>());
    }

    /**
     * Plays one tick. All snakes move at once, and only then are collisions checked, so the order of the snakes never
     * matters.
     *
     * @param moves a direction for each living snake, and for no other
     * @throws IllegalMoveException if a snake can't move in the direction given
     */
    public StepResult step(GameState state, Map<SnakeId, Direction> moves) {
        requirePlayable(state, moves);
        var events = new ArrayList<GameEvent>();

        var moved = new ArrayList<Snake>();
        for (var snake : state.livingSnakes()) {
            var target = snake.head().next(moves.get(snake.id()));
            boolean eats = state.apples().contains(target);
            if (eats) {
                events.add(new GameEvent.AppleEaten(snake.id(), target));
            }
            moved.add(snake.moved(moves.get(snake.id()), eats));
        }

        var knockouts = knockouts(state, moved);
        knockouts.forEach((id, cause) -> events.add(new GameEvent.SnakeKnockedOut(id, cause)));

        var next = withApplesRefilled(afterMoves(state, moved, knockouts), events);
        if (rules.mode().isOver(next)) {
            next = next.endedWith(rules.mode().winCondition().decide(next));
            events.add(new GameEvent.GameEnded(next.outcome().orElseThrow()));
        }
        return new StepResult(next, events);
    }

    private static void requirePlayable(GameState state, Map<SnakeId, Direction> moves) {
        if (state.ended()) {
            throw new IllegalStateException("The game has already ended");
        }
        var living = new HashSet<SnakeId>();
        for (var snake : state.livingSnakes()) {
            living.add(snake.id());
        }
        if (!moves.keySet().equals(living)) {
            throw new IllegalArgumentException("Expected moves for " + living + ", got " + moves.keySet());
        }
        for (var snake : state.livingSnakes()) {
            var direction = moves.get(snake.id());
            if (!snake.canMove(direction)) {
                throw new IllegalMoveException(snake, direction);
            }
        }
    }

    /** Ordered by snake, so that events are reproducible. */
    private static Map<SnakeId, KnockoutCause> knockouts(GameState before, List<Snake> moved) {
        var bodies = new HashSet<Cell>();
        moved.forEach(snake -> bodies.addAll(snake.body()));
        var corpses = new HashSet<Cell>();
        before.corpses().forEach(corpse -> corpses.addAll(corpse.cells()));

        var knockouts = new LinkedHashMap<SnakeId, KnockoutCause>();
        for (var snake : moved) {
            if (!before.arena().contains(snake.head())) {
                knockouts.put(snake.id(), KnockoutCause.WALL);
            } else if (meetsAnotherHead(before, moved, snake)) {
                knockouts.put(snake.id(), KnockoutCause.HEAD_TO_HEAD);
            } else if (bodies.contains(snake.head())) {
                knockouts.put(snake.id(), KnockoutCause.BODY);
            } else if (corpses.contains(snake.head())) {
                knockouts.put(snake.id(), KnockoutCause.CORPSE);
            }
        }
        return knockouts;
    }

    private static boolean meetsAnotherHead(GameState before, List<Snake> moved, Snake snake) {
        var previousHead = before.snake(snake.id()).head();
        return moved.stream().filter(rival -> !rival.id().equals(snake.id())).anyMatch(rival -> {
            boolean sameCell = rival.head().equals(snake.head());
            boolean swapped = rival.head().equals(previousHead)
                    && before.snake(rival.id()).head().equals(snake.head());
            return sameCell || swapped;
        });
    }

    private GameState afterMoves(GameState before, List<Snake> moved, Map<SnakeId, KnockoutCause> knockouts) {
        var updated = new HashMap<SnakeId, Snake>();
        var corpses = new ArrayList<Corpse>();
        before.corpses().stream().filter(corpse -> corpse.ticksLeft() > 1).map(Corpse::aged).forEach(corpses::add);

        for (var snake : moved) {
            boolean knockedOut = knockouts.containsKey(snake.id());
            updated.put(snake.id(), knockedOut ? snake.knockedOut() : snake.survivedTick());
            if (knockedOut && rules.corpseTicks() > 0) {
                corpses.add(corpseOf(snake, before.arena()));
            }
        }

        var snakes = before.snakes().stream()
                .map(snake -> updated.getOrDefault(snake.id(), snake))
                .toList();
        var apples = new HashSet<>(before.apples());
        moved.forEach(snake -> apples.remove(snake.head()));
        return new GameState(
                before.arena(), before.tick() + 1, snakes, corpses, apples, before.random(), Optional.empty());
    }

    private Corpse corpseOf(Snake snake, Arena arena) {
        var cells = new HashSet<>(snake.cells());
        cells.removeIf(cell -> !arena.contains(cell));
        return new Corpse(snake.id(), cells, rules.corpseTicks());
    }

    private GameState withApplesRefilled(GameState state, List<GameEvent> events) {
        var apples = new HashSet<>(state.apples());
        var random = state.random();
        var free = freeCells(state);
        while (apples.size() < rules.apples() && !free.isEmpty()) {
            var draw = random.draw(free.size());
            var cell = free.remove(draw.value());
            random = draw.next();
            apples.add(cell);
            events.add(new GameEvent.AppleAppeared(cell));
        }
        return new GameState(
                state.arena(), state.tick(), state.snakes(), state.corpses(), apples, random, state.outcome());
    }

    /** In reading order, so that the same draw always picks the same cell. */
    private static List<Cell> freeCells(GameState state) {
        var taken = new HashSet<>(state.apples());
        state.livingSnakes().forEach(snake -> taken.addAll(snake.cells()));
        state.corpses().forEach(corpse -> taken.addAll(corpse.cells()));

        var free = new ArrayList<Cell>();
        for (int y = 0; y < state.arena().height(); y++) {
            for (int x = 0; x < state.arena().width(); x++) {
                var cell = new Cell(x, y);
                if (!taken.contains(cell)) {
                    free.add(cell);
                }
            }
        }
        return free;
    }
}

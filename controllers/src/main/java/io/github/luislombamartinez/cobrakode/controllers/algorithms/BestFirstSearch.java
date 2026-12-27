package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.ArenaView;
import io.github.luislombamartinez.cobrakode.controllers.CellContent;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Lifetime;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredMap;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredPriorityQueue;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Always explores the most promising cell next: the one with the lowest cost so far plus estimated cost to go. The
 * estimate is all that separates Dijkstra's algorithm from A*.
 */
public final class BestFirstSearch implements PathSearch {

    /** Guesses the cost from a cell to the nearest apple. It must never guess too high, or the path may not be shortest. */
    @FunctionalInterface
    interface Estimate {
        int from(Cell cell, List<Cell> apples);
    }

    private record Candidate(Cell cell, int cost, int estimate) {
        int total() {
            return cost + estimate;
        }
    }

    /** Between equally good candidates, the one that seems closest to an apple goes first. */
    private static final Comparator<Candidate> MOST_PROMISING =
            Comparator.comparingInt(Candidate::total).thenComparingInt(Candidate::estimate);

    private static final int STEP_COST = 1;

    private final boolean looksForApples;
    private final Estimate estimate;

    private BestFirstSearch(boolean looksForApples, Estimate estimate) {
        this.looksForApples = looksForApples;
        this.estimate = estimate;
    }

    /** Knows nothing about where the apples are, so it explores evenly in every direction. */
    public static BestFirstSearch dijkstra() {
        return new BestFirstSearch(false, (cell, apples) -> 0);
    }

    /** Looks up where the apples are and explores towards them. */
    public static BestFirstSearch aStar() {
        return new BestFirstSearch(true, BestFirstSearch::distanceToNearest);
    }

    @Override
    public Optional<Direction> firstMove(ArenaView view, Workbench workbench) {
        var apples = looksForApples ? view.apples() : List.<Cell>of();
        MeteredPriorityQueue<Candidate> frontier = workbench.priorityQueue(Lifetime.TICK, MOST_PROMISING);
        MeteredMap<Cell, Integer> costs = workbench.map(Lifetime.TICK);
        var trail = new Trail(view.head(), workbench);
        frontier.add(new Candidate(view.head(), 0, estimate.from(view.head(), apples)));
        costs.put(view.head(), 0);

        while (!frontier.isEmpty()) {
            var current = frontier.remove();
            if (current.cost() > costs.get(current.cell()).orElseThrow()) {
                continue; // A cheaper way here was found after this candidate was added.
            }
            if (!current.cell().equals(view.head()) && view.contentAt(current.cell()) == CellContent.APPLE) {
                return trail.firstMoveTo(current.cell());
            }
            for (var direction : Direction.values()) {
                var neighbour = current.cell().next(direction);
                int cost = current.cost() + STEP_COST;
                var known = costs.get(neighbour);
                if (known.isPresent() && known.get() <= cost || !view.contentAt(neighbour).isSafe()) {
                    continue;
                }
                costs.put(neighbour, cost);
                trail.record(neighbour, direction);
                frontier.add(new Candidate(neighbour, cost, estimate.from(neighbour, apples)));
            }
        }
        return Optional.empty();
    }

    private static int distanceToNearest(Cell cell, List<Cell> apples) {
        return apples.stream().mapToInt(cell::distanceTo).min().orElse(0);
    }
}

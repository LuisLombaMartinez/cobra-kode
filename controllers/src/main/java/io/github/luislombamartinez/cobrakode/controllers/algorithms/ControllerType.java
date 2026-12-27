package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.Controller;
import io.github.luislombamartinez.cobrakode.engine.RandomSequence;

/** The controllers a game can be configured with. */
public enum ControllerType {
    RANDOM {
        @Override
        public Controller create(RandomSequence random) {
            return new RandomController(random);
        }
    },
    BFS {
        @Override
        public Controller create(RandomSequence random) {
            return new PathfindingController(new BreadthFirstSearch());
        }
    },
    DIJKSTRA {
        @Override
        public Controller create(RandomSequence random) {
            return new PathfindingController(BestFirstSearch.dijkstra());
        }
    },
    ASTAR {
        @Override
        public Controller create(RandomSequence random) {
            return new PathfindingController(BestFirstSearch.aStar());
        }
    };

    /** @param random this snake's own randomness, for the controllers that need it */
    public abstract Controller create(RandomSequence random);
}

package io.github.luislombamartinez.cobrakode.controllers.algorithms;

import io.github.luislombamartinez.cobrakode.controllers.ArenaView;
import io.github.luislombamartinez.cobrakode.controllers.Controller;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Lifetime;
import io.github.luislombamartinez.cobrakode.controllers.thinking.MeteredQueue;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Workbench;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.RandomSequence;
import java.util.Objects;

/** Takes any safe direction, with no plan. */
public final class RandomController implements Controller {

    private RandomSequence random;

    public RandomController(RandomSequence random) {
        this.random = Objects.requireNonNull(random);
    }

    @Override
    public Direction decide(ArenaView view, Workbench workbench) {
        MeteredQueue<Direction> safe = workbench.queue(Lifetime.TICK);
        for (var direction : Direction.values()) {
            if (view.canMove(direction) && view.contentAt(view.head().next(direction)).isSafe()) {
                safe.add(direction);
            }
        }
        if (safe.isEmpty()) {
            return view.heading();
        }
        var draw = random.draw(safe.size());
        random = draw.next();
        for (int skipped = 0; skipped < draw.value(); skipped++) {
            safe.remove();
        }
        return safe.remove();
    }
}

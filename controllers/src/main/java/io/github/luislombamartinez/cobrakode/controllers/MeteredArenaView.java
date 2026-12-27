package io.github.luislombamartinez.cobrakode.controllers;

import io.github.luislombamartinez.cobrakode.controllers.thinking.Meter;
import io.github.luislombamartinez.cobrakode.engine.Cell;
import io.github.luislombamartinez.cobrakode.engine.Direction;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.engine.Snake;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Shows the whole arena, and charges a meter for every look. */
final class MeteredArenaView implements ArenaView {

    private final GameState state;
    private final GameRules rules;
    private final Snake self;
    private final Meter meter;
    private final Map<Cell, CellContent> contents = new HashMap<>();

    MeteredArenaView(GameState state, GameRules rules, Snake self, Meter meter) {
        this.state = state;
        this.rules = rules;
        this.self = self;
        this.meter = meter;
        state.corpses().forEach(corpse -> corpse.cells().forEach(cell -> contents.put(cell, CellContent.CORPSE)));
        state.livingSnakes().forEach(snake -> snake.cells().forEach(cell -> contents.put(cell, CellContent.SNAKE)));
        state.apples().forEach(cell -> contents.put(cell, CellContent.APPLE));
    }

    @Override
    public Cell head() {
        return self.head();
    }

    @Override
    public Direction heading() {
        return self.heading();
    }

    @Override
    public int length() {
        return self.length();
    }

    @Override
    public GameRules rules() {
        return rules;
    }

    @Override
    public boolean canMove(Direction direction) {
        return self.canMove(direction);
    }

    @Override
    public CellContent contentAt(Cell cell) {
        meter.spendTime();
        return state.arena().contains(cell) ? contents.getOrDefault(cell, CellContent.FREE) : CellContent.WALL;
    }

    @Override
    public List<Cell> apples() {
        return state.apples().stream()
                .sorted(Comparator.comparingInt(Cell::y).thenComparingInt(Cell::x))
                .peek(apple -> meter.spendTime())
                .toList();
    }

    @Override
    public List<RivalView> rivals() {
        return state.livingSnakes().stream()
                .filter(snake -> !snake.id().equals(self.id()))
                .peek(rival -> meter.spendTime())
                .map(rival -> new RivalView(rival.head(), rival.heading(), rival.length()))
                .toList();
    }
}

package io.github.luislombamartinez.cobrakode.engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the snakes start: near the side walls, facing inwards. Two or four snakes start in symmetric positions, so none
 * has an advantage.
 */
public record StartingLineUp(int snakes, int length) {

    public static final int MAX_SNAKES = 4;

    public StartingLineUp {
        if (snakes < 1 || snakes > MAX_SNAKES) {
            throw new IllegalArgumentException("A game has 1 to " + MAX_SNAKES + " snakes, got " + snakes);
        }
        if (length < 1) {
            throw new IllegalArgumentException("A snake needs at least a head, got length " + length);
        }
    }

    List<Snake> placeIn(Arena arena) {
        if (arena.width() < 2 * length + 2 || arena.height() < 2) {
            throw new IllegalArgumentException("Snakes of length " + length + " don't fit in a " + arena.width() + "x"
                    + arena.height() + " arena");
        }
        int left = length;
        int right = arena.width() - 1 - length;
        int top = arena.height() / 4;
        int bottom = arena.height() - 1 - top;
        var heads = List.of(new Cell(left, top), new Cell(right, bottom), new Cell(right, top), new Cell(left, bottom));

        var placed = new ArrayList<Snake>();
        for (int index = 0; index < snakes; index++) {
            var head = heads.get(index);
            placed.add(facing(head.x() == left ? Direction.RIGHT : Direction.LEFT, head, new SnakeId(index)));
        }
        return placed;
    }

    private Snake facing(Direction heading, Cell head, SnakeId id) {
        var cells = new ArrayList<Cell>();
        var cell = head;
        for (int segment = 0; segment < length; segment++) {
            cells.add(cell);
            cell = cell.next(heading.opposite());
        }
        return new Snake(id, cells, heading, true, 0);
    }
}

package io.github.luislombamartinez.cobrakode.renderer.ascii;

import io.github.luislombamartinez.cobrakode.engine.GameEvent;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.runner.GameConfiguration;
import io.github.luislombamartinez.cobrakode.runner.GameObserver;
import io.github.luislombamartinez.cobrakode.runner.Play;
import java.io.PrintStream;
import java.util.List;
import java.util.Objects;

/** Shows a game live, redrawing each tick over the last one. */
public final class AsciiTerminal implements GameObserver {

    private static final String CLEAR_SCREEN = "\u001B[H\u001B[2J";

    private final PrintStream terminal;
    private AsciiRenderer renderer;

    public AsciiTerminal(PrintStream terminal) {
        this.terminal = Objects.requireNonNull(terminal);
    }

    @Override
    public void started(GameConfiguration configuration, GameState state) {
        renderer = new AsciiRenderer(configuration);
        show(renderer.start(state));
    }

    @Override
    public void ticked(GameState state, List<Play> plays, List<GameEvent> events) {
        show(renderer.tick(state, plays, events));
    }

    private void show(String tick) {
        terminal.print(CLEAR_SCREEN + tick);
        terminal.flush();
    }
}

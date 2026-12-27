package io.github.luislombamartinez.cobrakode.renderer.ascii;

import io.github.luislombamartinez.cobrakode.engine.GameEvent;
import io.github.luislombamartinez.cobrakode.engine.GameState;
import io.github.luislombamartinez.cobrakode.runner.GameConfiguration;
import io.github.luislombamartinez.cobrakode.runner.GameObserver;
import io.github.luislombamartinez.cobrakode.runner.Play;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;

/** Writes every tick of a game, one after another. */
public final class AsciiFile implements GameObserver {

    private final Appendable output;
    private AsciiRenderer renderer;

    public AsciiFile(Appendable output) {
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void started(GameConfiguration configuration, GameState state) {
        renderer = new AsciiRenderer(configuration);
        write(renderer.start(state));
    }

    @Override
    public void ticked(GameState state, List<Play> plays, List<GameEvent> events) {
        write("\n" + renderer.tick(state, plays, events));
    }

    private void write(String text) {
        try {
            output.append(text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

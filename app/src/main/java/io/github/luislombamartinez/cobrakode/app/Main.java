package io.github.luislombamartinez.cobrakode.app;

import io.github.luislombamartinez.cobrakode.renderer.ascii.AsciiFile;
import io.github.luislombamartinez.cobrakode.renderer.ascii.AsciiTerminal;
import io.github.luislombamartinez.cobrakode.runner.GameObserver;
import io.github.luislombamartinez.cobrakode.runner.GameRunner;
import io.github.luislombamartinez.cobrakode.runner.Pacer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import tools.jackson.core.JacksonException;

/** Runs the game described by a configuration file, or by standard input. */
public final class Main {

    private static final String USAGE = """
            Usage: cobra-kode [CONFIGURATION]

            CONFIGURATION is a JSON file, or - to read it from standard input.
            Without one, the default game is played.""";

    private Main() {}

    public static void main(String[] arguments) {
        System.exit(run(arguments));
    }

    static int run(String... arguments) {
        if (arguments.length > 1 || arguments.length == 1 && arguments[0].equals("--help")) {
            System.err.println(USAGE);
            return arguments.length > 1 ? 2 : 0;
        }
        try {
            play(ConfigurationFile.parse(arguments.length == 0 ? "{}" : read(arguments[0])));
            return 0;
        } catch (IllegalArgumentException | JacksonException | IOException | UncheckedIOException e) {
            System.err.println("cobra-kode: " + e.getMessage());
            return 1;
        }
    }

    private static String read(String source) throws IOException {
        return source.equals("-")
                ? new String(System.in.readAllBytes(), StandardCharsets.UTF_8)
                : Files.readString(Path.of(source));
    }

    private static void play(ConfigurationFile configuration) throws IOException {
        var game = configuration.toGame();
        var output = configuration.output();
        var observers = new ArrayList<GameObserver>();
        if (output.terminal()) {
            observers.add(new AsciiTerminal(System.out));
        }
        var runner = new GameRunner(output.terminal() ? pausing(output.tickMillis()) : Pacer.NONE);

        if (output.file() == null) {
            runner.run(game, observers);
            return;
        }
        try (var file = Files.newBufferedWriter(Path.of(output.file()))) {
            observers.add(new AsciiFile(file));
            runner.run(game, observers);
        }
    }

    private static Pacer pausing(int millis) {
        return () -> {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for the next tick", e);
            }
        };
    }
}

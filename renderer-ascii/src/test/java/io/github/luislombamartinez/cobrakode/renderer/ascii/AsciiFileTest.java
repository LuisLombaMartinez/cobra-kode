package io.github.luislombamartinez.cobrakode.renderer.ascii;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.luislombamartinez.cobrakode.controllers.algorithms.ControllerType;
import io.github.luislombamartinez.cobrakode.controllers.thinking.Budget;
import io.github.luislombamartinez.cobrakode.engine.Arena;
import io.github.luislombamartinez.cobrakode.engine.GameMode;
import io.github.luislombamartinez.cobrakode.engine.GameRules;
import io.github.luislombamartinez.cobrakode.runner.GameConfiguration;
import io.github.luislombamartinez.cobrakode.runner.GameRunner;
import io.github.luislombamartinez.cobrakode.runner.Pacer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Compares complete games with saved ones. After an intended change to the rules or the drawing, regenerate them with
 * {@code UPDATE_SAVED_GAMES=true ./gradlew :renderer-ascii:test} and review the difference.
 */
class AsciiFileTest {

    private static final Path SAVED_GAMES = Path.of("src/test/resources/saved-games");

    @ParameterizedTest
    @CsvSource({"standard, 1", "last-snake-standing, 2"})
    void aGameLooksLikeTheSavedOne(String mode, long seed) throws IOException {
        var output = new StringBuilder();
        new GameRunner(Pacer.NONE).run(game(mode, seed), List.of(new AsciiFile(output)));

        var saved = SAVED_GAMES.resolve(mode + ".txt");
        if (Boolean.parseBoolean(System.getenv("UPDATE_SAVED_GAMES"))) {
            Files.createDirectories(SAVED_GAMES);
            Files.writeString(saved, output, StandardCharsets.UTF_8);
        }
        assertThat(output.toString()).isEqualTo(Files.readString(saved, StandardCharsets.UTF_8));
    }

    private static GameConfiguration game(String mode, long seed) {
        var gameMode = mode.equals("standard") ? GameMode.standard(40) : GameMode.lastSnakeStanding(40);
        return new GameConfiguration(
                new Arena(12, 8),
                List.of(ControllerType.values()),
                3,
                new GameRules(1, 1, gameMode),
                new Budget(400, 200),
                seed);
    }
}

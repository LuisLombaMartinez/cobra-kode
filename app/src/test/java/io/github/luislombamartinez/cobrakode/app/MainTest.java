package io.github.luislombamartinez.cobrakode.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.luislombamartinez.cobrakode.controllers.algorithms.ControllerType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.core.JacksonException;

class MainTest {

    @TempDir
    private Path directory;

    @Test
    void savesEveryTickOnlyWhenAsked() throws IOException {
        var saved = directory.resolve("game.txt");

        assertThat(play("""
                {"seed": 1, "tickLimit": 5, "output": {"terminal": false}}""")).isZero();
        assertThat(saved).doesNotExist();

        assertThat(play("""
                {"seed": 1, "tickLimit": 5, "output": {"terminal": false, "file": "%s"}}""".formatted(saved)))
                .isZero();
        assertThat(saved).content().contains("Tick 0 (seed 1)", "Tick 5");
    }

    @Test
    void whatIsLeftOutTakesItsDefault() {
        var configuration = ConfigurationFile.parse("{\"seed\": 7, \"snakes\": [\"bfs\"]}");

        assertThat(configuration.toGame().controllers()).isEqualTo(List.of(ControllerType.BFS));
        assertThat(configuration.toGame().arena().width()).isEqualTo(20);
        assertThat(configuration.output().terminal()).isTrue();
        assertThat(configuration.output().file()).isNull();
    }

    @Test
    void misspelledSettingsAreRejected() {
        assertThatThrownBy(() -> ConfigurationFile.parse("{\"sneks\": []}")).isInstanceOf(JacksonException.class);
    }

    @Test
    void aBadConfigurationFailsWithoutAStackTrace() throws IOException {
        assertThat(play("{\"snakes\": [\"bfs\", \"bfs\", \"bfs\", \"bfs\", \"bfs\"]}")).isEqualTo(1);
        assertThat(Main.run(directory.resolve("missing.json").toString())).isEqualTo(1);
    }

    private int play(String json) throws IOException {
        var file = directory.resolve("configuration.json");
        Files.writeString(file, json);
        return Main.run(file.toString());
    }
}

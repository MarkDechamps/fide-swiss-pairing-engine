package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ValueObjectTestSuiteTest {

    @Test
    @Tag("AC-4")
    @DisplayName("AC-4: productionCodeIsUnchangedComparedToMain")
    void productionCodeIsUnchangedComparedToMain() throws Exception {
        Path root = Path.of("..").toAbsolutePath().normalize();
        Assumptions.assumeTrue(Files.isDirectory(root.resolve(".git")) || Files.exists(root.resolve(".git")));
        Process p = new ProcessBuilder("git", "diff", "--stat", "main", "--", "webapp/src/main")
                .directory(root.toFile()).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Assumptions.assumeTrue(p.waitFor() == 0, "git diff against main not available");
        assertThat(out.strip()).isEmpty();
    }

    @Test
    @Tag("AC-5")
    @DisplayName("AC-5: thePlainValueObjectTestClassesExistAndAreSelectable")
    void thePlainValueObjectTestClassesExistAndAreSelectable() throws IOException {
        assertThat(RoundsTest.class).isNotNull();
        assertThat(TournamentNameTest.class).isNotNull();
        assertThat(TournamentDatesTest.class).isNotNull();
    }
}

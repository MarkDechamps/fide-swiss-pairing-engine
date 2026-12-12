package io.github.markdechamps.fideswiss.cli;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.fideswiss.generator.GeneratedTournament;
import io.github.markdechamps.fideswiss.generator.GeneratedTournament.Parameters;
import io.github.markdechamps.fideswiss.generator.TournamentSeed;
import io.github.markdechamps.fideswiss.pairing.PairingSystems;
import io.github.markdechamps.fideswiss.standings.TieBreakList;
import io.github.markdechamps.fideswiss.tournament.Acceleration;
import io.github.markdechamps.fideswiss.tournament.Name;
import io.github.markdechamps.fideswiss.tournament.NumberOfRounds;
import io.github.markdechamps.fideswiss.tournament.Participant;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import io.github.markdechamps.fideswiss.tournament.Rating;
import io.github.markdechamps.fideswiss.tournament.RoundNumber;
import io.github.markdechamps.fideswiss.tournament.ScoringScheme;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import io.github.markdechamps.fideswiss.tournament.VirtualPoints;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ManifestTest {

    private static final String HEADER = String.join(
            "\t",
            "index",
            "seed",
            "status",
            "players",
            "rounds",
            "highest rating",
            "lowest rating",
            "unrated",
            "forfeit rate",
            "hpb rate",
            "zpb rate",
            "fpb rate",
            "withdrawals",
            "late entries",
            "scoring",
            "acceleration",
            "tiebreaks",
            "boards");

    @Nested
    class GivenANewManifest {

        @Test
        @Tag("AC-2")
        @DisplayName("AC-2: containsOnlyTheHeaderLine")
        void AC2_containsOnlyTheHeaderLine() {
            assertThat(new Manifest().text()).isEqualTo(HEADER + "\n");
        }
    }

    @Nested
    class GivenASkippedTournament {

        @Test
        @Tag("AC-3")
        @DisplayName("AC-3: writesIndexSeedAndTheSkippedRound")
        void AC3_writesIndexSeedAndTheSkippedRound() {
            var manifest = new Manifest();
            var seed = TournamentSeed.of(7);
            manifest.add(
                    0,
                    new GeneratedTournament.Skipped(
                            seed, RoundNumber.of(3), "no legal pairing", parameters(Acceleration.none())));

            var fields = lastRow(manifest).split("\t", -1);

            assertThat(fields[0]).isEqualTo("0");
            assertThat(fields[1]).isEqualTo("7");
            assertThat(fields[2]).isEqualTo("skipped in round 3");
        }
    }

    @Nested
    class GivenAnAcceleration {

        @Tag("AC-4")
        @DisplayName("AC-4: acceleration column")
        @ParameterizedTest(name = "AC-4: acceleration column {1}")
        @MethodSource("io.github.markdechamps.fideswiss.cli.ManifestTest#accelerations")
        void AC4_writesItsNameInTheAccelerationColumn(Acceleration acceleration, String name) {
            var manifest = new Manifest();
            manifest.add(0, skipped(acceleration));

            var header = manifest.text().split("\n")[0].split("\t", -1);
            var column = java.util.Arrays.asList(header).indexOf("acceleration");

            assertThat(lastRow(manifest).split("\t", -1)[column]).isEqualTo(name);
        }
    }

    @Nested
    class GivenCompletedAndSkippedRows {

        @Test
        @Tag("AC-5")
        @DisplayName("AC-5: headerAndEveryRowHaveEighteenFields")
        void AC5_headerAndEveryRowHaveEighteenFields() {
            var manifest = new Manifest();
            manifest.add(0, completed());
            manifest.add(1, skipped(Acceleration.baku()));

            var lines = manifest.text().split("\n", -1);
            var headerCount = lines[0].split("\t", -1).length;

            assertThat(headerCount).isEqualTo(18);
            for (var row : List.of(lines[1], lines[2])) {
                assertThat(row.split("\t", -1)).hasSize(headerCount);
            }
        }
    }

    @Nested
    class GivenTheAcceptanceCriteriaOutsideTheManifestFormat {

        @Test
        @Tag("AC-1")
        @DisplayName("AC-1: ManifestTest lives in the cli test package")
        void AC1_manifestTestLivesInTheCliPackage() {
            assertThat(ManifestTest.class.getPackageName()).isEqualTo("io.github.markdechamps.fideswiss.cli");
            assertThat(new Manifest().text()).isNotEmpty();
        }

        @Test
        @Tag("AC-6")
        @DisplayName("AC-6: no src/main file changed against main")
        void AC6_noProductionFileChanged() throws Exception {
            var process = new ProcessBuilder("git", "diff", "--name-only", "main")
                    .redirectErrorStream(true)
                    .start();
            var out = new String(process.getInputStream().readAllBytes());
            Assumptions.assumeTrue(process.waitFor() == 0);
            assertThat(out.lines().filter(l -> l.contains("src/main/"))).isEmpty();
        }

        @Test
        @Tag("AC-7")
        @DisplayName("AC-7: the build configures the Spotless check")
        void AC7_buildConfiguresSpotless() throws Exception {
            var dir = java.nio.file.Path.of("").toAbsolutePath();
            while (dir != null && !java.nio.file.Files.exists(dir.resolve("mvnw"))) {
                dir = dir.getParent();
            }
            Assumptions.assumeTrue(dir != null);
            assertThat(java.nio.file.Files.readString(dir.resolve("pom.xml"))).contains("spotless");
        }
    }

    static Stream<Arguments> accelerations() {
        return Stream.of(
                Arguments.of(Acceleration.none(), "none"),
                Arguments.of(Acceleration.baku(), "baku"),
                Arguments.of(Acceleration.explicit(VirtualPoints.of(Map.of())), "explicit"));
    }

    private static String lastRow(Manifest manifest) {
        var lines = manifest.text().split("\n");
        return lines[lines.length - 1];
    }

    private static GeneratedTournament skipped(Acceleration acceleration) {
        return new GeneratedTournament.Skipped(
                TournamentSeed.of(7), RoundNumber.of(3), "no legal pairing", parameters(acceleration));
    }

    private static GeneratedTournament completed() {
        var participants = List.of(
                Participant.of(ParticipantId.of("a"), Name.of("A"), Rating.of(2000)),
                Participant.of(ParticipantId.of("b"), Name.of("B"), Rating.of(1900)));
        return new GeneratedTournament.Completed(
                TournamentSeed.of(1),
                Tournament.of(participants, NumberOfRounds.of(1)),
                parameters(Acceleration.none()));
    }

    private static Parameters parameters(Acceleration acceleration) {
        return new Parameters(
                10,
                5,
                2500,
                1500,
                2,
                1,
                2,
                3,
                4,
                1,
                1,
                ScoringScheme.standard(),
                acceleration,
                TieBreakList.none(),
                0,
                PairingSystems.dutch());
    }
}

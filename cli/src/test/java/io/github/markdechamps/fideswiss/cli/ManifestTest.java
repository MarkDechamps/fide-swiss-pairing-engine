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
        void containsOnlyTheHeaderLine() {
            assertThat(new Manifest().text()).isEqualTo(HEADER + "\n");
        }
    }

    @Nested
    class GivenASkippedTournament {

        @Test
        @Tag("AC-3")
        void writesIndexSeedAndTheSkippedRound() {
            var manifest = new Manifest();
            var seed = TournamentSeed.of(7);
            manifest.add(
                    0,
                    new GeneratedTournament.Skipped(
                            seed, RoundNumber.of(3), "no legal pairing", parameters(Acceleration.none())));

            var fields = lastRow(manifest).split("\t", -1);

            assertThat(fields[0]).isEqualTo("0");
            assertThat(fields[1]).isEqualTo(seed.toString());
            assertThat(fields[2]).isEqualTo("skipped in round 3");
        }
    }

    @Nested
    class GivenAnAcceleration {

        @Tag("AC-4")
        @ParameterizedTest
        @MethodSource("io.github.markdechamps.fideswiss.cli.ManifestTest#accelerations")
        void writesItsNameInTheAccelerationColumn(Acceleration acceleration, String name) {
            var manifest = new Manifest();
            manifest.add(0, skipped(acceleration));

            assertThat(lastRow(manifest).split("\t", -1)[15]).isEqualTo(name);
        }
    }

    @Nested
    class GivenCompletedAndSkippedRows {

        @Test
        @Tag("AC-5")
        void headerAndEveryRowHaveEighteenFields() {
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

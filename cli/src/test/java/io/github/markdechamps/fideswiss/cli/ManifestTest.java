package io.github.markdechamps.fideswiss.cli;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.fideswiss.generator.GeneratedTournament;
import io.github.markdechamps.fideswiss.generator.TournamentSeed;
import io.github.markdechamps.fideswiss.pairing.PairingSystems;
import io.github.markdechamps.fideswiss.standings.TieBreakList;
import io.github.markdechamps.fideswiss.tournament.Acceleration;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import io.github.markdechamps.fideswiss.tournament.Points;
import io.github.markdechamps.fideswiss.tournament.RoundNumber;
import io.github.markdechamps.fideswiss.tournament.ScoringScheme;
import io.github.markdechamps.fideswiss.tournament.VirtualPoints;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ManifestTest {

    @Test
    void emptyManifestContainsOnlyTheHeader() {
        assertThat(new Manifest().text())
                .isEqualTo(
                        "index\tseed\tstatus\tplayers\trounds\thighest rating\tlowest rating\tunrated\tforfeit rate"
                                + "\thpb rate\tzpb rate\tfpb rate\twithdrawals\tlate entries\tscoring\tacceleration\ttiebreaks\tboards\n");
    }

    @Test
    void skippedRowIdentifiesTheSeedAndRound() {
        var manifest = new Manifest();
        manifest.add(0, skipped(Acceleration.none()));

        var fields = manifest.text().lines().skip(1).findFirst().orElseThrow().split("\t", -1);

        assertThat(fields).startsWith("0", "7", "skipped in round 3");
    }

    @Test
    void writesEachAccelerationModeWithoutChangingTheColumnCount() {
        var manifest = new Manifest();
        var virtualPoints = VirtualPoints.of(Map.of(ParticipantId.of("1"), Map.of(RoundNumber.FIRST, Points.of(1))));
        manifest.add(0, skipped(Acceleration.none()));
        manifest.add(1, skipped(Acceleration.baku()));
        manifest.add(2, skipped(Acceleration.explicit(virtualPoints)));

        var rows = manifest.text().lines().map(line -> line.split("\t", -1)).toList();

        assertThat(rows).hasSize(4).allSatisfy(fields -> assertThat(fields).hasSize(18));
        assertThat(rows.getFirst()[15]).isEqualTo("acceleration");
        assertThat(rows.subList(1, 4)).extracting(fields -> fields[15]).containsExactly("none", "baku", "explicit");
    }

    private static GeneratedTournament.Skipped skipped(Acceleration acceleration) {
        var parameters = new GeneratedTournament.Parameters(
                12,
                5,
                2200,
                1600,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                ScoringScheme.standard(),
                acceleration,
                TieBreakList.none(),
                0,
                PairingSystems.dutch());
        return new GeneratedTournament.Skipped(TournamentSeed.of(7), RoundNumber.of(3), "no legal pairing", parameters);
    }
}

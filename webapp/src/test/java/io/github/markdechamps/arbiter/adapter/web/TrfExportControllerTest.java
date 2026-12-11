package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.arbiter.support.WebApp;
import io.github.markdechamps.fideswiss.tournament.GameOutcome;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import io.github.markdechamps.fideswiss.trf.TrfReader;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TrfExportControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    TournamentRepository repository;

    /** Round 1 with a forfeit win on board 1 and a half-point loss on board 2. */
    private TournamentId tournamentWithForfeitAndOddResult(WebApp app) {
        TournamentId id = app.seed(4, 3);
        app.pairNextRound(id);
        app.enterResult(id, 1, 1, "f1");
        app.enterResult(id, 1, 2, "h1");
        return id;
    }

    @Test
    @Tag("AC-7")
    void AC_7_trf_is_a_trf_attachment_written_by_the_library() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = tournamentWithForfeitAndOddResult(app);

        HttpResponse<String> response = app.get("/tournaments/" + id.value() + "/trf");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Disposition"))
                .hasValueSatisfying(v -> assertThat(v).startsWith("attachment").containsPattern("filename=\"?[^\"]+\\.trf"));
        assertThat(TrfReader.read(response.body()).recordedRounds()).hasSize(1);
    }

    @Test
    @Tag("AC-7")
    void AC_7_exported_trf_read_back_equals_the_original_tournament() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = tournamentWithForfeitAndOddResult(app);
        Tournament original = repository.find(id).orElseThrow();
        assertThat(original.rounds()).as("round 1 recorded once complete").hasSize(1);
        assertThat(original.rounds().getFirst().boards().stream().map(b -> b.outcome()))
                .containsExactly(GameOutcome.WHITE_WINS_BY_FORFEIT, GameOutcome.WHITE_HALF_BLACK_ZERO);

        HttpResponse<String> response = app.get("/tournaments/" + id.value() + "/trf");

        assertThat(response.statusCode()).isEqualTo(200);
        Tournament readBack = TrfReader.read(response.body()).tournament();
        assertThat(readBack.participants()).isEqualTo(original.participants());
        assertThat(readBack.rounds()).isEqualTo(original.rounds());
    }
}

package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.arbiter.support.Html;
import io.github.markdechamps.arbiter.support.WebApp;
import io.github.markdechamps.fideswiss.tournament.GameOutcome;
import io.github.markdechamps.fideswiss.tournament.Outcome;
import java.net.http.HttpResponse;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ResultEntryControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    TournamentRepository repository;

    @ParameterizedTest(name = "{0} is stored as {1} and shown as {2}")
    @Tag("AC-1")
    @CsvSource({
        "1,WHITE_WINS,1-0",
        "d,DRAW,½-½",
        "0,BLACK_WINS,0-1",
        "f1,WHITE_WINS_BY_FORFEIT,+/-",
        "f2,BLACK_WINS_BY_FORFEIT,-/+",
        "f0,DOUBLE_FORFEIT,-/-",
        "h1,WHITE_HALF_BLACK_ZERO,½-0",
        "h2,WHITE_ZERO_BLACK_HALF,0-½",
        "z,BOTH_ZERO,0-0"
    })
    void AC_1_each_of_the_nine_outcomes_is_stored_and_displayed_exactly(
            String code, GameOutcome stored, String displayed) {
        WebApp app = new WebApp(port, repository);
        TournamentId id = app.seed(2, 3);
        app.pairNextRound(id);

        HttpResponse<String> response = app.enterResult(id, 1, 1, code);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(Html.textOf(app.roundPage(id, 1), "result-1")).isEqualTo(displayed);
        assertThat(storedOutcomeOfBoardOne(id)).contains(stored);
    }

    @Test
    @Tag("AC-2")
    void AC_2_unknown_code_shows_a_visible_error_and_saves_nothing() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = app.seed(2, 3);
        app.pairNextRound(id);

        HttpResponse<String> response = app.enterResult(id, 1, 1, "banana");

        assertThat(Html.has(response.body(), "result-error")).isTrue();
        assertThat(Html.textOf(app.roundPage(id, 1), "result-1")).isEmpty();
        assertThat(storedOutcomeOfBoardOne(id)).isEmpty();
    }

    private Optional<Outcome> storedOutcomeOfBoardOne(TournamentId id) {
        return repository.find(id).stream()
                .flatMap(t -> t.rounds().stream())
                .flatMap(r -> r.boards().stream())
                .map(b -> b.outcome())
                .findFirst();
    }
}

package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.arbiter.support.Html;
import io.github.markdechamps.arbiter.support.WebApp;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PairNextRoundControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    TournamentRepository repository;

    private TournamentId roundOneWithResults(WebApp app, int boardsWithResult) {
        TournamentId id = app.seed(6, 3);
        app.pairNextRound(id);
        for (int board = 1; board <= boardsWithResult; board++) {
            app.enterResult(id, 1, board, "d");
        }
        return id;
    }

    private void assertPairingBlocked(WebApp app, TournamentId id, int missing) {
        String page = app.tournamentPage(id);
        assertThat(Html.openTagOf(page, "pair-next-round")).contains("disabled");
        assertThat(Html.textOf(page, "round-incomplete"))
                .isEqualTo("Round 1 is incomplete: " + missing + " board(s) without a result.");

        HttpResponse<String> direct = app.pairNextRound(id);

        assertThat(direct.statusCode()).isBetween(400, 499);
        assertThat(app.get("/tournaments/" + id.value() + "/rounds/2").statusCode()).isEqualTo(404);
    }

    @Test
    @Tag("AC-3")
    void AC_3_round_with_no_results_blocks_pairing_and_names_all_boards() {
        WebApp app = new WebApp(port, repository);

        assertPairingBlocked(app, roundOneWithResults(app, 0), 3);
    }

    @Test
    @Tag("AC-3")
    void AC_3_round_with_all_but_one_result_blocks_pairing_and_names_one_board() {
        WebApp app = new WebApp(port, repository);

        assertPairingBlocked(app, roundOneWithResults(app, 2), 1);
    }

    @Test
    @Tag("AC-3")
    void AC_3_complete_round_enables_pairing_and_the_next_round_is_added() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = roundOneWithResults(app, 3);

        String page = app.tournamentPage(id);
        assertThat(Html.openTagOf(page, "pair-next-round")).isNotEmpty().doesNotContain("disabled");
        assertThat(Html.has(page, "round-incomplete")).isFalse();

        HttpResponse<String> paired = app.pairNextRound(id);

        assertThat(paired.statusCode()).isEqualTo(200);
        assertThat(app.get("/tournaments/" + id.value() + "/rounds/2").statusCode()).isEqualTo(200);
    }
}

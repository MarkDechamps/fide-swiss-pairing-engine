package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.arbiter.support.Html;
import io.github.markdechamps.arbiter.support.WebApp;
import io.github.markdechamps.fideswiss.tournament.GameOutcome;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ResultCorrectionTest {

    @LocalServerPort
    int port;

    @Autowired
    TournamentRepository repository;

    /** Four players, round 1 complete with white winning both boards. */
    private TournamentId completedRoundOne(WebApp app) {
        TournamentId id = app.seed(4, 3);
        app.pairNextRound(id);
        app.enterResult(id, 1, 1, "1");
        app.enterResult(id, 1, 2, "1");
        return id;
    }

    private List<String> pairingsOf(String roundPage) {
        List<String> pairings = new ArrayList<>();
        for (int board = 1; board <= 2; board++) {
            pairings.add(Html.textOf(roundPage, "board-white-" + board) + " v "
                    + Html.textOf(roundPage, "board-black-" + board));
        }
        return pairings;
    }

    @Test
    @Tag("AC-4")
    void AC_4_correcting_a_result_after_a_later_round_was_paired_updates_it_and_logs_it() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = completedRoundOne(app);
        app.pairNextRound(id);

        HttpResponse<String> corrected = app.enterResult(id, 1, 1, "0");

        assertThat(corrected.statusCode()).isEqualTo(200);
        assertThat(Html.textOf(app.roundPage(id, 1), "result-1")).isEqualTo("0-1");
        assertThat(repository.find(id).orElseThrow().rounds().getFirst().boards().getFirst().outcome())
                .isEqualTo(GameOutcome.BLACK_WINS);
    }

    @Test
    @Tag("AC-4")
    void AC_4_a_correction_appends_a_tournament_log_entry_visible_in_the_app() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = completedRoundOne(app);

        app.enterResult(id, 1, 1, "0");

        String log = app.get("/tournaments/" + id.value() + "/log").body();
        List<String> entries = Html.segments(log, "log-entry");
        assertThat(entries).hasSize(1);
        String entry = entries.getFirst();
        assertThat(Html.textOf(entry, "log-time")).matches("(?s).*\\d{4}-\\d{2}-\\d{2}.*");
        assertThat(Html.textOf(entry, "log-round")).isEqualTo("1");
        assertThat(Html.textOf(entry, "log-board")).isEqualTo("1");
        assertThat(Html.textOf(entry, "log-old")).isEqualTo("1-0");
        assertThat(Html.textOf(entry, "log-new")).isEqualTo("0-1");
    }

    @Test
    @Tag("AC-5")
    void AC_5_correction_with_a_later_round_paired_keeps_its_pairings_and_warns() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = completedRoundOne(app);
        app.pairNextRound(id);
        List<String> before = pairingsOf(app.roundPage(id, 2));
        assertThat(before).allSatisfy(pairing -> assertThat(pairing).isNotEqualTo(" v "));

        app.enterResult(id, 1, 1, "0");

        assertThat(pairingsOf(app.roundPage(id, 2))).isEqualTo(before);
        String roundOne = app.roundPage(id, 1);
        assertThat(Html.has(roundOne, "later-rounds-warning")).isTrue();
        assertThat(Html.textOf(roundOne, "later-rounds-warning")).containsIgnoringCase("later pairings");
    }

    @Test
    @Tag("AC-5")
    void AC_5_correction_with_no_later_round_paired_shows_no_warning() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = completedRoundOne(app);

        app.enterResult(id, 1, 1, "0");

        assertThat(Html.textOf(app.roundPage(id, 1), "result-1")).isEqualTo("0-1");
        assertThat(Html.has(app.roundPage(id, 1), "later-rounds-warning")).isFalse();
    }
}

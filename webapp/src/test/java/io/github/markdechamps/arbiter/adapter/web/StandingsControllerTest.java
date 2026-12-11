package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.arbiter.support.Html;
import io.github.markdechamps.arbiter.support.WebApp;
import io.github.markdechamps.fideswiss.standings.Standing;
import io.github.markdechamps.fideswiss.standings.Standings;
import io.github.markdechamps.fideswiss.standings.TieBreakCode;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StandingsControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    TournamentRepository repository;

    @Test
    @Tag("AC-6")
    void AC_6_standings_equal_the_library_standings_with_one_column_per_tie_break() {
        WebApp app = new WebApp(port, repository);
        TournamentId id = app.seed(6, 3, "BH, SB");
        app.pairNextRound(id);
        String[] codes = {"1", "d", "0"};
        for (int board = 1; board <= 3; board++) {
            app.enterResult(id, 1, board, codes[board - 1]);
        }

        HttpResponse<String> response = app.get("/tournaments/" + id.value() + "/standings");

        assertThat(response.statusCode()).isEqualTo(200);
        Standings expected = repository.find(id).orElseThrow().standings();
        List<TieBreakCode> tieBreaks = expected.tieBreakList().codes();
        assertThat(tieBreaks).hasSize(2);
        String page = response.body();
        assertThat(Html.has(page, "col-rank")).isTrue();
        assertThat(Html.has(page, "col-name")).isTrue();
        assertThat(Html.has(page, "col-score")).isTrue();
        for (int i = 0; i < tieBreaks.size(); i++) {
            assertThat(Html.textOf(page, "col-tiebreak-" + i)).isEqualTo(tieBreaks.get(i).toString());
        }
        assertThat(Html.has(page, "col-tiebreak-" + tieBreaks.size())).isFalse();

        List<String> rows = Html.segments(page, "standing-row");
        assertThat(rows).hasSize(6);
        for (int r = 0; r < rows.size(); r++) {
            Standing standing = expected.ranked().get(r);
            String row = rows.get(r);
            assertThat(Html.textOf(row, "cell-rank")).isEqualTo(standing.rank().toString());
            assertThat(Html.textOf(row, "cell-name")).isEqualTo(standing.participant().name().value());
            assertThat(Html.textOf(row, "cell-score")).isEqualTo(standing.score().toString());
            for (int i = 0; i < tieBreaks.size(); i++) {
                assertThat(Html.textOf(row, "cell-tiebreak-" + i))
                        .isEqualTo(standing.tieBreakValues().get(i).toString());
            }
        }
    }
}

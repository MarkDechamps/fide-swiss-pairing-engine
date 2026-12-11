package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.github.markdechamps.arbiter.support.ArbiterUi;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ArbiterJourneyIT {

    @Test
    @Tag("AC-8")
    void AC_8_create_register_pair_enter_every_result_and_read_the_standings() {
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            ArbiterUi ui = new ArbiterUi(page, System.getProperty("webapp.port"));

            ui.createTournamentWithPlayers(4, 3);
            ui.pairNextRound();
            for (int board = 1; board <= 2; board++) {
                ui.find("result-input-" + board).fill("1");
                ui.find("result-input-" + board).press("Enter");
                int saved = board;
                assertThat(ui.eventually(() -> "1-0".equals(ui.displayedResult(saved))))
                        .as("board " + board + " saved")
                        .isTrue();
            }
            ui.find("standings-link").click();

            assertThat(ui.exists("col-rank")).isTrue();
            assertThat(ui.exists("col-name")).isTrue();
            assertThat(ui.exists("col-score")).isTrue();
            assertThat(ui.exists("col-tiebreak-0")).as("at least one tie-break column").isTrue();
            List<String> scores = page.locator("[data-testid=\"cell-score\"]").allInnerTexts().stream()
                    .map(String::trim)
                    .sorted()
                    .toList();
            assertThat(scores).containsExactly("0", "0", "1", "1");
            assertThat(page.locator("[data-testid=\"cell-rank\"]").allInnerTexts()).hasSize(4);
        }
    }
}

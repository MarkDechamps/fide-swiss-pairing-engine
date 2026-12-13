package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.github.markdechamps.arbiter.support.ArbiterUi;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ResultEntryKeyboardIT {

    @Test
    @Tag("AC-2")
    void AC_2_typing_a_code_and_pressing_enter_saves_it_and_focuses_the_next_boards_field() {
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            ArbiterUi ui = new ArbiterUi(page, System.getProperty("webapp.port"));
            ui.createTournamentWithPlayers(4, 3);
            ui.pairNextRound();

            ui.find("result-input-1").focus();
            page.keyboard().type("f1");
            page.keyboard().press("Enter");

            assertThat(ui.eventually(() -> "+/-".equals(ui.displayedResult(1)))).as("board 1 shows +/-").isTrue();
            assertThat(ui.eventually(() -> "result-input-2".equals(ui.focusedTestId())))
                    .as("focus moved to board 2, was " + ui.focusedTestId())
                    .isTrue();

            page.keyboard().type("d");
            page.keyboard().press("Enter");

            assertThat(ui.eventually(() -> "½-½".equals(ui.displayedResult(2)))).as("board 2 shows ½-½").isTrue();
        }
    }

    @Test
    @Tag("AC-2")
    void AC_2_unknown_code_in_the_browser_shows_a_visible_error_and_saves_nothing() {
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            ArbiterUi ui = new ArbiterUi(page, System.getProperty("webapp.port"));
            ui.createTournamentWithPlayers(4, 3);
            ui.pairNextRound();

            ui.find("result-input-1").focus();
            page.keyboard().type("qq");
            page.keyboard().press("Enter");

            assertThat(ui.eventually(() -> ui.exists("result-error") && page.isVisible("[data-testid=\"result-error\"]")))
                    .as("visible error")
                    .isTrue();
            assertThat(ui.displayedResult(1)).isEmpty();
        }
    }
}

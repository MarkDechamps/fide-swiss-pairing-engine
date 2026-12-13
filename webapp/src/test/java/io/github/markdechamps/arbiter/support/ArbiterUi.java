package io.github.markdechamps.arbiter.support;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.function.BooleanSupplier;

/**
 * Browser-side contract of the pages (data-testid attributes). Every lookup asserts the element exists first, so a
 * missing page fails on an assertion rather than on a Playwright timeout.
 */
public final class ArbiterUi {
    private final Page page;
    private final String baseUrl;

    public ArbiterUi(Page page, String port) {
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();
        this.page = page;
        this.baseUrl = "http://localhost:" + port;
    }

    public Locator find(String testId) {
        Locator locator = page.locator("[data-testid=\"" + testId + "\"]");
        assertThat(locator.count()).as("element " + testId + " on " + page.url()).isGreaterThan(0);
        return locator.first();
    }

    public boolean exists(String testId) {
        return page.locator("[data-testid=\"" + testId + "\"]").count() > 0;
    }

    /** Creates a tournament and registers players "Player 1".."Player n", rated 2400 down in steps of 50. */
    public void createTournamentWithPlayers(int players, int rounds) {
        page.navigate(baseUrl + "/");
        find("new-tournament").click();
        find("tournament-name").fill("Journey Open");
        find("tournament-rounds").fill(Integer.toString(rounds));
        find("create-tournament").click();
        for (int i = 1; i <= players; i++) {
            find("player-name").fill("Player " + i);
            find("player-rating").fill(Integer.toString(2400 - 50 * i));
            find("add-player").click();
        }
    }

    public void pairNextRound() {
        find("pair-next-round").click();
    }

    public String displayedResult(int board) {
        return find("result-" + board).innerText().trim();
    }

    public String focusedTestId() {
        Object id = page.evaluate("document.activeElement && document.activeElement.dataset.testid");
        return id == null ? "" : id.toString();
    }

    /** Polls up to three seconds; the page may reload or move focus after a keystroke. */
    public boolean eventually(BooleanSupplier condition) {
        for (int i = 0; i < 30; i++) {
            if (condition.getAsBoolean()) {
                return true;
            }
            page.waitForTimeout(100);
        }
        return condition.getAsBoolean();
    }
}

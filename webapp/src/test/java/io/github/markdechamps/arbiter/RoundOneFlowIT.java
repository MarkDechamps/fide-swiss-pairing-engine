package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Runs against the packaged app started with the {@code e2e} profile, which seeds a Preparing tournament with a
 * registered field of players.
 */
class RoundOneFlowIT {

    private static String text(Page page, String testId) {
        var element = page.locator("[data-testid=\"" + testId + "\"]");
        assertThat(element.count()).as("element " + testId + " is on the page").isGreaterThan(0);
        return element.first().innerText();
    }

    @Test
    @Tag("AC-7")
    @DisplayName("AC-7 the arbiter requests round 1 pairing and publishes it")
    void AC_7_the_arbiter_requests_round_1_pairing_and_publishes_it() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/round");
            assertThat(text(page, "lifecycle")).contains("Preparing");

            assertThat(page.locator("[data-testid=\"request-pairing\"]").count()).isGreaterThan(0);
            page.click("[data-testid=\"request-pairing\"]");

            assertThat(page.isVisible("[data-testid=\"pairing-table\"]")).isTrue();
            assertThat(page.locator("[data-testid=\"board-row\"]").count()).isGreaterThan(0);
            assertThat(text(page, "board")).isEqualTo("1");
            assertThat(text(page, "white")).isNotBlank();
            assertThat(text(page, "black")).isNotBlank();
            assertThat(text(page, "round-state")).contains("Proposed");

            assertThat(page.locator("[data-testid=\"publish-round\"]").count()).isGreaterThan(0);
            page.click("[data-testid=\"publish-round\"]");

            assertThat(text(page, "round-state")).contains("Published");
            assertThat(text(page, "lifecycle")).contains("Running");
        }
    }
}

package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TournamentCreationIT {

    @Test
    @Tag("AC-6")
    void AC_6_arbiter_creates_a_tournament_and_sees_it_preparing_in_the_list() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/");

            assertThat(page.locator("[data-testid=\"new-tournament\"]").count())
                    .as("New tournament link on the home page")
                    .isEqualTo(1);
            page.click("[data-testid=\"new-tournament\"]");
            page.fill("[name=\"name\"]", "Playwright Open");
            page.fill("[name=\"startDate\"]", "2026-03-01");
            page.fill("[name=\"endDate\"]", "2026-03-03");
            String profileId = page.locator("[name=\"profile\"] option").last().getAttribute("value");
            page.selectOption("[name=\"profile\"]", profileId);
            page.fill("[name=\"rounds\"]", "5");
            page.click("button[type=\"submit\"]");

            page.waitForSelector("[data-testid=\"tournament-name\"]:has-text(\"Playwright Open\")");
            assertThat(page.innerText("[data-testid=\"tournament-list\"]"))
                    .contains("Playwright Open")
                    .contains("Preparing");
        }
    }
}

package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class PlayersIT {
    private static void add(Page page, String name, String rating) {
        try {
            doAdd(page, name, rating);
        } catch (PlaywrightException e) {
            throw new AssertionError("Players page does not offer the add form or list: " + e.getMessage(), e);
        }
    }

    private static void doAdd(Page page, String name, String rating) {
        page.fill("[data-testid=\"add-player-form\"] [name=\"name\"]", name);
        page.fill("[data-testid=\"add-player-form\"] [name=\"rating\"]", rating);
        page.press("[data-testid=\"add-player-form\"] [name=\"rating\"]", "Enter");
        page.waitForSelector("[data-testid=\"player-row\"]:has-text(\"" + name + "\")");
    }

    private static List<String> rowTexts(Page page) {
        return page.locator("[data-testid=\"player-row\"]").allInnerTexts();
    }

    private static int indexOf(List<String> rows, String name) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).contains(name)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    @Tag("AC-8")
    void AC_8_players_added_out_of_order_with_enter_are_listed_by_rating_then_name() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();
        String run = UUID.randomUUID().toString().substring(0, 6);
        String low = "Low" + run;
        String high = "High" + run;
        String mid = "Mid" + run;
        String tieB = "Beta" + run;
        String tieA = "Alpha" + run;

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.setDefaultTimeout(3000);
            page.navigate("http://localhost:" + port + "/players");

            add(page, low, "1500");
            add(page, high, "2300");
            add(page, mid, "1900");
            add(page, tieB, "1000");
            add(page, tieA, "1000");

            List<String> rows = rowTexts(page);
            assertThat(indexOf(rows, high)).isNotNegative().isLessThan(indexOf(rows, mid));
            assertThat(indexOf(rows, mid)).isLessThan(indexOf(rows, low));
            assertThat(indexOf(rows, low)).isLessThan(indexOf(rows, tieA));
            assertThat(indexOf(rows, tieA)).isLessThan(indexOf(rows, tieB));
        }
    }

    @Test
    @Tag("AC-5")
    void AC_5_after_a_successful_add_the_form_is_empty_and_focus_is_on_the_name_field() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();
        String name = "Focus" + UUID.randomUUID().toString().substring(0, 6);

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.setDefaultTimeout(3000);
            page.navigate("http://localhost:" + port + "/players");

            add(page, name, "1234");

            assertThat(page.inputValue("[data-testid=\"add-player-form\"] [name=\"name\"]")).isEmpty();
            assertThat(page.inputValue("[data-testid=\"add-player-form\"] [name=\"rating\"]")).isEmpty();
            assertThat((Object) page.evaluate("document.activeElement && document.activeElement.name"))
                    .isEqualTo("name");
        }
    }

    @Test
    @Tag("AC-9")
    void AC_9_after_an_add_by_enter_the_form_is_empty_and_focus_is_on_the_name_field() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();
        String name = "Enter" + UUID.randomUUID().toString().substring(0, 6);

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.setDefaultTimeout(3000);
            page.navigate("http://localhost:" + port + "/players");

            add(page, name, "1234");

            assertThat(page.inputValue("[data-testid=\"add-player-form\"] [name=\"name\"]")).isEmpty();
            assertThat((Object) page.evaluate("document.activeElement && document.activeElement.name"))
                    .isEqualTo("name");
        }
    }

    @Test
    @Tag("AC-12")
    void AC_12_three_players_added_with_the_keyboard_are_listed_by_rating_descending_then_name() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();
        String run = UUID.randomUUID().toString().substring(0, 6);
        String low = "Low" + run;
        String high = "High" + run;
        String mid = "Mid" + run;

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.setDefaultTimeout(3000);
            page.navigate("http://localhost:" + port + "/players");

            for (String[] p : new String[][] {{low, "1500"}, {high, "2300"}, {mid, "1900"}}) {
                try {
                    page.focus("[data-testid=\"add-player-form\"] [name=\"name\"]");
                    page.keyboard().type(p[0]);
                    page.fill("[data-testid=\"add-player-form\"] [name=\"rating\"]", "");
                    page.focus("[data-testid=\"add-player-form\"] [name=\"rating\"]");
                    page.keyboard().type(p[1]);
                    page.keyboard().press("Enter");
                    page.waitForSelector("[data-testid=\"player-row\"]:has-text(\"" + p[0] + "\")");
                } catch (PlaywrightException e) {
                    throw new AssertionError("Players page does not support keyboard adding: " + e.getMessage(), e);
                }
            }

            List<String> rows = rowTexts(page);
            assertThat(indexOf(rows, high)).isNotNegative().isLessThan(indexOf(rows, mid));
            assertThat(indexOf(rows, mid)).isLessThan(indexOf(rows, low));
        }
    }
}

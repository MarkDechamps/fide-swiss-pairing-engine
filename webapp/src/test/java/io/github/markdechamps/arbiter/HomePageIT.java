package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class HomePageIT {

    @Test
    @Tag("SKELETON-5")
    void SKELETON_5_home_page_has_title_arbiter_and_a_visible_home_card() {
        String port = System.getProperty("webapp.port");
        assertThat(port).as("webapp.port set by failsafe").isNotBlank();

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/");

            assertThat(page.title()).isEqualTo("Arbiter");
            assertThat(page.isVisible("[data-testid=\"home-card\"]")).isTrue();
        }
    }
}

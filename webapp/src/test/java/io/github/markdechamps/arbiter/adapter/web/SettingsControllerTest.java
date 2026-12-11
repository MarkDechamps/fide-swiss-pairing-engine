package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.support.Fixtures;
import io.github.markdechamps.fideswiss.tournament.SwissRulesEdition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(WebTestConfig.class)
class SettingsControllerTest {
    @LocalServerPort
    int port;

    @Autowired
    Fixtures.InMemoryRepository repository;

    @Autowired
    Fixtures.CountingEngine engine;

    WebSupport web;

    @BeforeEach
    void freshTournament() {
        web = new WebSupport(port);
        WebSupport.reseed(repository, engine, 7);
    }

    @Test
    @Tag("AC-3")
    void AC_3_settings_are_a_form_while_preparing_and_a_change_is_applied() throws Exception {
        String page = web.get("/settings");
        assertThat(page).contains("data-testid=\"settings-form\"").doesNotContain("data-testid=\"settings-readonly\"");

        web.post("/settings", "swissRulesEdition", "PRE_2026");

        assertThat(repository.load().settings().swissRulesEdition()).isEqualTo(SwissRulesEdition.PRE_2026);
    }

    @Test
    @Tag("AC-3")
    void AC_3_once_running_the_settings_are_read_only_and_a_change_gives_a_validation_error() throws Exception {
        web.post("/round/pairing");
        web.post("/round/publish");
        SwissRulesEdition before = repository.load().settings().swissRulesEdition();

        String page = web.get("/settings");
        assertThat(page).contains("data-testid=\"settings-readonly\"").doesNotContain("data-testid=\"settings-form\"");

        String rejected = web.post("/settings", "swissRulesEdition", "PRE_2026");

        assertThat(WebSupport.texts(rejected, "settings-error")).isNotEmpty();
        assertThat(repository.load().settings().swissRulesEdition()).isEqualTo(before);
    }
}

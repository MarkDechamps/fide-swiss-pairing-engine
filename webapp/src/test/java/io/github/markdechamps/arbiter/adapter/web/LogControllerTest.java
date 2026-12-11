package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.support.Fixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(WebTestConfig.class)
class LogControllerTest {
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
    @Tag("AC-6")
    void AC_6_the_log_page_lists_the_successful_actions_in_order_and_skips_refused_ones() throws Exception {
        assertThat(WebSupport.logTypes(web.get("/log"))).isEmpty();

        web.post("/round/pairing");
        web.post("/round/adjust", "type", "swap-colours", "board", "1");
        web.post("/round/publish");
        web.post("/round/unpublish");
        web.post("/round/repair");
        web.post("/round/publish");
        web.post("/settings", "swissRulesEdition", "PRE_2026");

        assertThat(WebSupport.logTypes(web.get("/log")))
                .containsExactly(
                        "PAIRING_REQUESTED",
                        "COLOURS_SWAPPED",
                        "ROUND_PUBLISHED",
                        "ROUND_UNPUBLISHED",
                        "ROUND_REPAIRED",
                        "ROUND_PUBLISHED");
    }
}

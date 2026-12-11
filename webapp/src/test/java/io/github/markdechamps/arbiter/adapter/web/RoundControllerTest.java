package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.arbiter.support.Fixtures;
import io.github.markdechamps.fideswiss.pairing.PairedBoard;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(WebTestConfig.class)
class RoundControllerTest {
    @LocalServerPort
    int port;

    @Autowired
    Fixtures.InMemoryRepository repository;

    @Autowired
    Fixtures.CountingEngine engine;

    @Autowired
    Fixtures.ScriptedChecker checker;

    WebSupport web;

    @BeforeEach
    void freshTournament() {
        web = new WebSupport(port);
        WebSupport.reseed(repository, engine, 7);
        checker.reset();
    }

    private static String name(io.github.markdechamps.fideswiss.tournament.ParticipantId id) {
        return "Player " + id.value().substring(1);
    }

    @Test
    @Tag("AC-1")
    void AC_1_requesting_round_1_shows_the_library_pairing_and_a_reload_does_not_pair_again() throws Exception {
        var expected = Fixtures.tournamentOf(7).pairNextRound();

        String page = web.post("/round/pairing");

        assertThat(WebSupport.texts(page, "white"))
                .containsExactlyElementsOf(expected.boards().stream().map(PairedBoard::white).map(RoundControllerTest::name).toList());
        assertThat(WebSupport.texts(page, "black"))
                .containsExactlyElementsOf(expected.boards().stream().map(PairedBoard::black).map(RoundControllerTest::name).toList());
        assertThat(WebSupport.texts(page, "board"))
                .containsExactlyElementsOf(expected.boards().stream().map(b -> String.valueOf(b.number().value())).toList());
        assertThat(WebSupport.texts(page, "bye")).containsExactly(name(expected.pairingAllocatedBye().orElseThrow()));
        assertThat(WebSupport.texts(page, "round-state")).anyMatch(t -> t.contains("Proposed"));

        String reloaded = web.get("/round");

        assertThat(WebSupport.texts(reloaded, "white")).isEqualTo(WebSupport.texts(page, "white"));
        assertThat(WebSupport.texts(reloaded, "black")).isEqualTo(WebSupport.texts(page, "black"));
        assertThat(engine.calls()).isEqualTo(1);
    }

    @Test
    @Tag("AC-2")
    void AC_2_an_illegal_change_is_rejected_with_its_violations_unless_acknowledged_with_a_reason() throws Exception {
        web.post("/round/pairing");
        String before = web.get("/round");
        checker.answering(Fixtures.illegal());

        String rejected = web.post("/round/adjust", "type", "swap-colours", "board", "1");
        String blank = web.post(
                "/round/adjust", "type", "swap-colours", "board", "1", "acknowledge", "true", "reason", "  ");

        assertThat(String.join(" ", WebSupport.texts(rejected, "check-result")))
                .contains("Two players must not play each other twice");
        assertThat(WebSupport.texts(blank, "white")).isEqualTo(WebSupport.texts(before, "white"));
        assertThat(WebSupport.logTypes(web.get("/log"))).containsExactly("PAIRING_REQUESTED");

        String accepted = web.post(
                "/round/adjust", "type", "swap-colours", "board", "1", "acknowledge", "true", "reason", "Agreed");

        assertThat(WebSupport.texts(accepted, "white")).isNotEmpty();
        assertThat(WebSupport.texts(accepted, "white").get(0)).isEqualTo(WebSupport.texts(before, "black").get(0));
        assertThat(WebSupport.logTypes(web.get("/log"))).containsExactly("PAIRING_REQUESTED", "OVERRIDE");
    }

    @Test
    @Tag("AC-2")
    void AC_2_a_legal_colour_swap_is_applied_directly() throws Exception {
        web.post("/round/pairing");
        String before = web.get("/round");

        String after = web.post("/round/adjust", "type", "swap-colours", "board", "1");

        assertThat(WebSupport.texts(after, "white")).isNotEmpty();

        assertThat(WebSupport.texts(after, "white").get(0)).isEqualTo(WebSupport.texts(before, "black").get(0));
        assertThat(WebSupport.texts(after, "black").get(0)).isEqualTo(WebSupport.texts(before, "white").get(0));
        assertThat(WebSupport.texts(after, "check-result")).isNotEmpty();
    }

    @Test
    @Tag("AC-3")
    void AC_3_publishing_shows_a_published_round_and_a_running_tournament() throws Exception {
        web.post("/round/pairing");
        assertThat(WebSupport.texts(web.get("/round"), "lifecycle")).anyMatch(t -> t.contains("Preparing"));

        String page = web.post("/round/publish");

        assertThat(WebSupport.texts(page, "round-state")).anyMatch(t -> t.contains("Published"));
        assertThat(WebSupport.texts(page, "lifecycle")).anyMatch(t -> t.contains("Running"));
    }

    @Test
    @Tag("AC-4")
    void AC_4_unpublish_and_repair_work_without_results_and_are_refused_with_a_message_when_a_result_exists()
            throws Exception {
        web.post("/round/pairing");
        web.post("/round/publish");

        String unpublished = web.post("/round/unpublish");
        assertThat(WebSupport.texts(unpublished, "round-state")).anyMatch(t -> t.contains("Proposed"));
        assertThat(WebSupport.texts(unpublished, "lifecycle")).anyMatch(t -> t.contains("Running"));
        web.post("/round/repair");
        assertThat(engine.calls()).isEqualTo(2);
        web.post("/round/publish");

        repository.save(repository.load().append(new LogEntry(
                Fixtures.START.plusSeconds(3600), ActionType.RESULT_ENTERED, Optional.empty(), Optional.empty())));
        int entries = repository.load().entries().size();
        String refused = web.post("/round/unpublish");

        assertThat(WebSupport.texts(refused, "error")).isNotEmpty().allMatch(t -> t.toLowerCase().contains("result"));
        assertThat(WebSupport.texts(refused, "round-state")).anyMatch(t -> t.contains("Published"));
        assertThat(repository.load().entries()).hasSize(entries);
    }

    @Test
    @Tag("AC-5")
    void AC_5_a_pairing_the_library_refuses_shows_a_readable_error_and_leaves_the_tournament_preparing()
            throws Exception {
        engine.refuseWith("At least two players are needed");

        String page = web.post("/round/pairing");

        assertThat(WebSupport.texts(page, "error"))
                .hasSize(1)
                .allMatch(t -> t.contains("At least two players are needed") && !t.contains("Exception"));
        assertThat(WebSupport.texts(page, "board")).isEmpty();
        assertThat(WebSupport.texts(page, "lifecycle")).anyMatch(t -> t.contains("Preparing"));
        assertThat(WebSupport.logTypes(web.get("/log"))).isEmpty();
        assertThat(repository.load().entries()).isEmpty();
    }
}

package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Contract: GET /players shows the Players screen of the current Tournament. POST /players adds, POST
 * /players/{id}/edit edits, POST /players/{id}/remove removes. Form fields: name, fideId, rating, title, federation,
 * birthDate, sex, club. A refused POST re-renders the screen (not a redirect) with the entered values and, per field,
 * an element data-testid="error-{field}". Markup: data-testid="add-player-form", "player-row", "edit-player",
 * "remove-player".
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PlayersControllerTest {
    @LocalServerPort
    int port;

    @Autowired
    TournamentPort tournaments;

    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void freshTournament() {
        tournaments.save(Tournament.preparing());
    }

    private HttpResponse<String> get() throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/players")).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, Map<String, String> form) throws Exception {
        String body = form.entrySet().stream()
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return client.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static Map<String, String> form(String name, String fideId, String rating) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("fideId", fideId);
        m.put("rating", rating);
        m.put("title", "");
        m.put("federation", "");
        m.put("birthDate", "");
        m.put("sex", "");
        m.put("club", "");
        return m;
    }

    private static Map<String, String> fullForm() {
        Map<String, String> m = form("Ana Boric", "1234567", "2100");
        m.put("title", "FM");
        m.put("federation", "CRO");
        m.put("birthDate", "1990-05-17");
        m.put("sex", "F");
        m.put("club", "ZSK Zagreb");
        return m;
    }

    private String rows() throws Exception {
        String body = get().body();
        int i = body.indexOf("data-testid=\"player-row\"");
        return i < 0 ? "" : body.substring(i);
    }

    private int logSize() {
        return tournaments.current().log().size();
    }

    @Test
    @Tag("AC-1")
    void AC_1_adding_a_player_lists_it_with_every_entered_value() throws Exception {
        post("/players", fullForm());

        assertThat(get().statusCode()).isEqualTo(200);
        assertThat(rows()).contains("Ana Boric", "1234567", "2100", "FM", "CRO", "1990-05-17", "ZSK Zagreb");
        assertThat(logSize()).isEqualTo(1);
    }

    @Test
    @Tag("AC-1")
    void AC_1_the_players_screen_of_a_preparing_tournament_has_the_add_form_with_all_fields() throws Exception {
        String body = get().body();

        assertThat(body).contains("data-testid=\"add-player-form\"");
        for (String field : new String[] {"name", "fideId", "rating", "title", "federation", "birthDate", "sex", "club"}) {
            assertThat(body).contains("name=\"" + field + "\"");
        }
    }

    @Test
    @Tag("AC-2")
    void AC_2_editing_a_player_shows_the_change() throws Exception {
        post("/players", fullForm());
        int id = playerAt(tournaments.current(), 0).id();
        Map<String, String> changed = form("Ana B.", "1234567", "2200");

        post("/players/" + id + "/edit", changed);

        assertThat(rows()).contains("Ana B.", "2200").doesNotContain("Ana Boric");
        assertThat(logSize()).isEqualTo(2);
    }

    @Test
    @Tag("AC-2")
    void AC_2_removing_a_player_takes_it_off_the_list() throws Exception {
        post("/players", form("Gone", "", ""));
        int id = playerAt(tournaments.current(), 0).id();

        post("/players/" + id + "/remove", Map.of());

        assertThat(get().body()).doesNotContain("Gone");
        assertThat(logSize()).isEqualTo(2);
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_blank_name_shows_an_error_on_the_name_field_and_changes_nothing() throws Exception {
        HttpResponse<String> response = post("/players", form("", "", ""));

        assertThat(response.body()).contains("data-testid=\"error-name\"");
        assertThat(logSize()).isZero();
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_bad_rating_shows_an_error_on_the_rating_field() throws Exception {
        for (String bad : new String[] {"-1", "12.5", "abc"}) {
            assertThat(post("/players", form("A", "", bad)).body()).contains("data-testid=\"error-rating\"");
        }
        assertThat(logSize()).isZero();
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_non_digit_fide_id_shows_an_error_on_the_fideId_field() throws Exception {
        assertThat(post("/players", form("A", "12A45", "")).body()).contains("data-testid=\"error-fideId\"");
        assertThat(logSize()).isZero();
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_duplicate_fide_id_shows_an_error_on_add_and_on_edit() throws Exception {
        post("/players", form("A", "111", ""));
        post("/players", form("B", "222", ""));
        assertThat(post("/players", form("C", "111", "")).body()).contains("data-testid=\"error-fideId\"");
        int bId = playerAt(tournaments.current(), 1).id();

        assertThat(post("/players/" + bId + "/edit", form("B", "111", "")).body())
                .contains("data-testid=\"error-fideId\"");
        assertThat(logSize()).isEqualTo(2);
    }

    @Test
    @Tag("AC-3")
    void AC_3_rating_zero_and_blank_fide_id_are_accepted() throws Exception {
        post("/players", form("Zero", "", "0"));

        assertThat(rows()).contains("Zero");
        assertThat(logSize()).isEqualTo(1);
    }

    @Test
    @Tag("AC-4")
    void AC_4_a_failed_submit_keeps_the_entered_values() throws Exception {
        Map<String, String> bad = fullForm();
        bad.put("rating", "abc");

        String body = post("/players", bad).body();

        assertThat(body).contains("data-testid=\"error-rating\"");
        assertThat(body).contains("Ana Boric", "1234567", "abc", "CRO", "1990-05-17", "ZSK Zagreb");
    }

    @Test
    @Tag("AC-4")
    void AC_4_the_list_is_ordered_by_rating_then_name_with_unrated_last() throws Exception {
        post("/players", form("Zoe", "", ""));
        post("/players", form("Zed", "", "1800"));
        post("/players", form("Bea", "", "2000"));
        post("/players", form("Abe", "", "1800"));

        String rows = rows();

        assertThat(rows.indexOf("Bea")).isPositive().isLessThan(rows.indexOf("Abe"));
        assertThat(rows.indexOf("Abe")).isLessThan(rows.indexOf("Zed"));
        assertThat(rows.indexOf("Zed")).isLessThan(rows.indexOf("Zoe"));
    }

    @Test
    @Tag("AC-7")
    void AC_7_players_added_out_of_rating_order_are_listed_by_rating_then_name() throws Exception {
        post("/players", form("Low", "", "1500"));
        post("/players", form("High", "", "2300"));
        post("/players", form("Mid", "", "1900"));
        post("/players", form("Beta", "", "1000"));
        post("/players", form("Alpha", "", "1000"));

        String rows = rows();

        assertThat(rows.indexOf("High")).isPositive().isLessThan(rows.indexOf("Mid"));
        assertThat(rows.indexOf("Mid")).isLessThan(rows.indexOf("Low"));
        assertThat(rows.indexOf("Low")).isLessThan(rows.indexOf("Alpha"));
        assertThat(rows.indexOf("Alpha")).isLessThan(rows.indexOf("Beta"));
    }

    @Test
    @Tag("AC-6")
    void AC_6_a_running_tournament_shows_no_add_form_and_no_edit_or_remove_controls() throws Exception {
        Tournament preparing = Tournament.preparing();
        preparing.register(
                new io.github.markdechamps.arbiter.domain.PlayerDetails("Kept", "", "", "", "", "", "", ""),
                java.time.Instant.parse("2026-01-01T00:00:00Z"));
        tournaments.save(Tournament.inLifecycle(Lifecycle.RUNNING, preparing.log()));

        String body = get().body();

        assertThat(get().statusCode()).isEqualTo(200);
        assertThat(body).contains("Kept");
        assertThat(body)
                .doesNotContain("data-testid=\"add-player-form\"")
                .doesNotContain("data-testid=\"edit-player\"")
                .doesNotContain("data-testid=\"remove-player\"");
    }

    private static io.github.markdechamps.arbiter.domain.Player playerAt(Tournament t, int index) {
        assertThat(t.players()).hasSizeGreaterThan(index);
        return t.players().get(index);
    }
}

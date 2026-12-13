package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Acceptance criteria AC-1 to AC-7 and AC-11 of the register-players ticket, through HTTP. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PlayersAcceptanceTest {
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

    private static Map<String, String> form(String name) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("name", name);
        for (String f : new String[] {"fideId", "rating", "title", "federation", "birthDate", "sex", "club"}) {
            m.put(f, "");
        }
        return m;
    }

    private static Map<String, String> with(Map<String, String> m, String key, String value) {
        m.put(key, value);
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

    private int playerCount() {
        return tournaments.current().players().size();
    }

    private static String errorOn(String body, String field) {
        int i = body.indexOf("data-testid=\"error-" + field + "\"");
        if (i < 0) {
            return "";
        }
        int end = body.indexOf("</", i);
        return body.substring(i, end < 0 ? body.length() : end);
    }

    @Test
    @Tag("AC-1")
    void AC_1_posting_all_eight_values_adds_one_player_listed_with_all_values() throws Exception {
        Map<String, String> m = form("Ann");
        m.put("fideId", "1234567");
        m.put("rating", "2100");
        m.put("title", "FM");
        m.put("federation", "NED");
        m.put("birthDate", "1990-05-17");
        m.put("sex", "F");
        m.put("club", "Utrecht SC");

        post("/players", m);

        assertThat(playerCount()).isEqualTo(1);
        assertThat(rows()).contains("Ann", "1234567", "2100", "FM", "NED", "1990-05-17", "F", "Utrecht SC");
    }

    @Test
    @Tag("AC-1")
    void AC_1_posting_only_a_name_adds_a_player_with_empty_optional_values() throws Exception {
        post("/players", form("Ann"));

        assertThat(playerCount()).isEqualTo(1);
        PlayerDetails d = tournaments.current().players().get(0).details();
        assertThat(d.name()).isEqualTo("Ann");
        assertThat(d.fideId()).isEmpty();
        assertThat(d.rating()).isEmpty();
        assertThat(d.title()).isEmpty();
        assertThat(d.federation()).isEmpty();
        assertThat(d.birthDate()).isEmpty();
        assertThat(d.sex()).isEmpty();
        assertThat(d.club()).isEmpty();
    }

    @Test
    @Tag("AC-2")
    void AC_2_posting_an_edit_changes_the_values_and_posting_remove_removes_the_player() throws Exception {
        post("/players", form("Ann"));
        int id = tournaments.current().players().get(0).id();

        post("/players/" + id + "/edit", with(form("Anna"), "rating", "1800"));
        assertThat(playerCount()).isEqualTo(1);
        assertThat(rows()).contains("Anna", "1800");

        post("/players/" + id + "/remove", Map.of());
        assertThat(playerCount()).isZero();
        assertThat(get().body()).doesNotContain("Anna");
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_blank_name_is_refused_with_the_message_on_the_name_field_and_the_list_is_unchanged() throws Exception {
        post("/players", form("Keep"));

        HttpResponse<String> response = post("/players", form(" "));

        assertThat(errorOn(response.body(), "name")).contains("Name is required");
        assertThat(playerCount()).isEqualTo(1);
    }

    @ParameterizedTest
    @Tag("AC-4")
    @ValueSource(strings = {"-1", "1.5", "abc", "2147483648"})
    void AC_4_a_bad_rating_is_refused_with_the_rating_message(String bad) throws Exception {
        HttpResponse<String> response = post("/players", with(form("A"), "rating", bad));

        assertThat(errorOn(response.body(), "rating")).contains("Rating must be a whole number, 0 or more");
        assertThat(playerCount()).isZero();
    }

    @ParameterizedTest
    @Tag("AC-4")
    @ValueSource(strings = {"0", ""})
    void AC_4_rating_zero_and_blank_are_accepted(String ok) throws Exception {
        post("/players", with(form("A"), "rating", ok));

        assertThat(playerCount()).isEqualTo(1);
    }

    @Test
    @Tag("AC-5")
    void AC_5_a_non_digit_fide_id_is_refused_with_the_fide_id_message() throws Exception {
        HttpResponse<String> response = post("/players", with(form("A"), "fideId", "12A4"));

        assertThat(errorOn(response.body(), "fideId")).contains("FIDE id must be digits only");
        assertThat(playerCount()).isZero();
    }

    @Test
    @Tag("AC-5")
    void AC_5_two_players_with_a_blank_fide_id_are_allowed() throws Exception {
        post("/players", form("A"));
        post("/players", form("B"));

        assertThat(playerCount()).isEqualTo(2);
    }

    @Test
    @Tag("AC-6")
    void AC_6_a_duplicate_fide_id_is_refused_on_add_and_on_edit_but_own_id_is_kept() throws Exception {
        post("/players", with(form("A"), "fideId", "111"));
        post("/players", with(form("B"), "fideId", "222"));

        assertThat(errorOn(post("/players", with(form("C"), "fideId", "111")).body(), "fideId"))
                .contains("Another player has this FIDE id");
        assertThat(playerCount()).isEqualTo(2);

        int bId = tournaments.current().players().stream()
                .filter(p -> p.details().name().equals("B"))
                .findFirst()
                .orElseThrow()
                .id();
        assertThat(errorOn(post("/players/" + bId + "/edit", with(form("B"), "fideId", "111")).body(), "fideId"))
                .contains("Another player has this FIDE id");

        post("/players/" + bId + "/edit", with(form("B2"), "fideId", "222"));
        assertThat(rows()).contains("B2");
    }

    @Test
    @Tag("AC-7")
    void AC_7_each_refused_field_shows_its_own_message() throws Exception {
        assertThat(errorOn(post("/players", with(form("A"), "title", "XX")).body(), "title")).isNotBlank();
        assertThat(errorOn(post("/players", with(form("A"), "federation", "ned")).body(), "federation")).isNotBlank();
        assertThat(errorOn(post("/players", with(form("A"), "birthDate", "17-05-1990")).body(), "birthDate"))
                .isNotBlank();
        assertThat(errorOn(post("/players", with(form("A"), "sex", "X")).body(), "sex")).isNotBlank();
        assertThat(playerCount()).isZero();
    }

    @Test
    @Tag("AC-7")
    void AC_7_one_submission_with_several_bad_fields_shows_every_error() throws Exception {
        Map<String, String> m = form("");
        m.put("fideId", "x");
        m.put("rating", "-1");
        m.put("title", "XX");
        m.put("federation", "ned");
        m.put("birthDate", "nope");
        m.put("sex", "X");

        String body = post("/players", m).body();

        for (String field : new String[] {"name", "fideId", "rating", "title", "federation", "birthDate", "sex"}) {
            assertThat(errorOn(body, field)).as("error on " + field).isNotBlank();
        }
        assertThat(playerCount()).isZero();
    }

    @Test
    @Tag("AC-11")
    void AC_11_when_not_preparing_the_screen_has_no_form_or_controls_and_posts_change_nothing() throws Exception {
        Tournament preparing = Tournament.preparing();
        preparing.register(new PlayerDetails("Kept", "", "", "", "", "", "", ""), Instant.parse("2026-01-01T00:00:00Z"));
        tournaments.save(Tournament.inLifecycle(Lifecycle.RUNNING, preparing.log()));
        int id = tournaments.current().players().get(0).id();

        String body = get().body();
        assertThat(body).contains("Kept");
        assertThat(body)
                .doesNotContain("data-testid=\"add-player-form\"")
                .doesNotContain("data-testid=\"edit-player\"")
                .doesNotContain("data-testid=\"remove-player\"");

        HttpResponse<String> add = post("/players", form("New"));
        HttpResponse<String> edit = post("/players/" + id + "/edit", form("Changed"));
        HttpResponse<String> remove = post("/players/" + id + "/remove", Map.of());

        for (HttpResponse<String> r : java.util.List.of(add, edit, remove)) {
            assertThat(r.statusCode()).isEqualTo(302);
            assertThat(r.headers().firstValue("Location").orElse("")).endsWith("/players");
        }
        assertThat(tournaments.current().players()).hasSize(1);
        assertThat(tournaments.current().players().get(0).details().name()).isEqualTo("Kept");
        assertThat(logSize()).isEqualTo(1);
    }
}

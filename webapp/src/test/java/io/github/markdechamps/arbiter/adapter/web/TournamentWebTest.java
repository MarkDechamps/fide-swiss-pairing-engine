package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.ProfileOption;
import io.github.markdechamps.arbiter.application.TournamentLog;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.ProfileId;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

/**
 * Conventions the markup must follow: inputs and the select are named name, startDate, endDate, profile, rounds;
 * a field message sits in an element with data-testid="error-&lt;field&gt;"; the home list rows use
 * data-testid tournament-name, tournament-dates (ISO dates), tournament-profile, tournament-rounds, tournament-state.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class TournamentWebTest {

    static final Instant NOW = Instant.parse("2026-02-01T10:15:30Z");

    @TestConfiguration
    static class Doubles {
        @Bean
        @Primary
        ProfileCatalogue testCatalogue() {
            return () -> List.of(
                    new ProfileOption(new ProfileId("dutch"), "Dutch System", "Edition 2017"),
                    new ProfileOption(new ProfileId("burstein"), "Burstein System", "Edition 2023"));
        }

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    TournamentRepository repository;

    @Autowired
    TournamentLog log;

    // ---- helpers

    private static MockHttpServletRequestBuilder form(
            String name, String start, String end, String profile, String rounds) {
        MockHttpServletRequestBuilder b = post("/tournaments");
        if (name != null) b.param("name", name);
        if (start != null) b.param("startDate", start);
        if (end != null) b.param("endDate", end);
        if (profile != null) b.param("profile", profile);
        if (rounds != null) b.param("rounds", rounds);
        return b;
    }

    private static MockHttpServletRequestBuilder valid(String name) {
        return form(name, "2026-03-01", "2026-03-03", "dutch", "5");
    }

    private MvcResult perform(MockHttpServletRequestBuilder b) throws Exception {
        return mvc.perform(b).andReturn();
    }

    private static String body(MvcResult r) throws Exception {
        return r.getResponse().getContentAsString();
    }

    static List<String> texts(String html, String testId) {
        Matcher m = Pattern.compile("data-testid=\"" + testId + "\"[^>]*>([^<]*)<").matcher(html);
        List<String> out = new ArrayList<>();
        while (m.find()) out.add(m.group(1).trim());
        return out;
    }

    static String inputValue(String html, String field) {
        Matcher tag = Pattern.compile("<input[^>]*name=\"" + field + "\"[^>]*>").matcher(html);
        if (!tag.find()) return null;
        Matcher v = Pattern.compile("value=\"([^\"]*)\"").matcher(tag.group());
        return v.find() ? v.group(1) : "";
    }

    private int count() {
        return repository.findAllNewestFirst().size();
    }

    // ---- AC-1

    @Test
    @Tag("AC-1")
    void AC_1_home_links_to_the_new_tournament_form() throws Exception {
        String html = body(perform(get("/")));

        assertThat(html).containsPattern("data-testid=\"new-tournament\"");
        assertThat(html).containsPattern("(?s)<a[^>]*data-testid=\"new-tournament\"[^>]*href=\"/tournaments/new\"|"
                + "<a[^>]*href=\"/tournaments/new\"[^>]*data-testid=\"new-tournament\"");
    }

    @Test
    @Tag("AC-1")
    void AC_1_form_has_five_fields_and_one_option_per_catalogue_profile_labelled_with_system_and_edition()
            throws Exception {
        MvcResult r = perform(get("/tournaments/new"));
        String html = body(r);

        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        for (String f : new String[] {"name", "startDate", "endDate", "rounds"}) {
            assertThat(html).containsPattern("<input[^>]*name=\"" + f + "\"");
        }
        assertThat(html).containsPattern("<select[^>]*name=\"profile\"");
        assertThat(html).containsPattern("<option[^>]*value=\"dutch\"[^>]*>[^<]*Dutch System[^<]*Edition 2017");
        assertThat(html).containsPattern("<option[^>]*value=\"burstein\"[^>]*>[^<]*Burstein System[^<]*Edition 2023");
    }

    @Test
    @Tag("AC-1")
    void AC_1_submitting_valid_values_creates_a_tournament_with_exactly_those_values() throws Exception {
        int before = count();

        perform(form("Spring Open", "2026-03-01", "2026-03-03", "dutch", "5"));

        assertThat(count()).isEqualTo(before + 1);
        Tournament t = repository.findAllNewestFirst().get(0);
        assertThat(t.name().value()).isEqualTo("Spring Open");
        assertThat(t.dates().start().toString()).isEqualTo("2026-03-01");
        assertThat(t.dates().end().toString()).isEqualTo("2026-03-03");
        assertThat(t.profileId().value()).isEqualTo("dutch");
        assertThat(t.rounds().value()).isEqualTo(5);
    }

    // ---- AC-2

    @Test
    @Tag("AC-2a")
    void AC_2a_blank_name_gives_422_with_a_message_on_name_and_no_tournament() throws Exception {
        for (String name : new String[] {"", "   "}) {
            int before = count();
            MvcResult r = perform(form(name, "2026-03-01", "2026-03-03", "dutch", "5"));

            assertThat(r.getResponse().getStatus()).isEqualTo(422);
            assertThat(texts(body(r), "error-name")).hasSize(1).allSatisfy(s -> assertThat(s).isNotBlank());
            assertThat(count()).isEqualTo(before);
        }
    }

    @Test
    @Tag("AC-2b")
    void AC_2b_end_before_start_gives_422_with_a_message_on_end_date() throws Exception {
        int before = count();
        MvcResult r = perform(form("Spring Open", "2026-03-03", "2026-03-02", "dutch", "5"));

        assertThat(r.getResponse().getStatus()).isEqualTo(422);
        assertThat(texts(body(r), "error-endDate")).hasSize(1).allSatisfy(s -> assertThat(s).isNotBlank());
        assertThat(count()).isEqualTo(before);
    }

    @Test
    @Tag("AC-2b")
    void AC_2b_end_equal_to_start_is_accepted() throws Exception {
        int before = count();
        MvcResult r = perform(form("One Day Cup", "2026-03-01", "2026-03-01", "dutch", "3"));

        assertThat(r.getResponse().getStatus()).isEqualTo(303);
        assertThat(count()).isEqualTo(before + 1);
    }

    @Test
    @Tag("AC-2c")
    void AC_2c_bad_rounds_give_422_with_a_message_on_rounds() throws Exception {
        for (String rounds : new String[] {"0", "-1", "abc"}) {
            int before = count();
            MvcResult r = perform(form("Spring Open", "2026-03-01", "2026-03-03", "dutch", rounds));

            assertThat(r.getResponse().getStatus()).as("rounds=" + rounds).isEqualTo(422);
            assertThat(texts(body(r), "error-rounds")).hasSize(1).allSatisfy(s -> assertThat(s).isNotBlank());
            assertThat(count()).isEqualTo(before);
        }
    }

    @Test
    @Tag("AC-2d")
    void AC_2d_missing_or_unknown_profile_gives_422_with_a_message_on_profile() throws Exception {
        for (String profile : new String[] {null, "no-such-profile"}) {
            int before = count();
            MvcResult r = perform(form("Spring Open", "2026-03-01", "2026-03-03", profile, "5"));

            assertThat(r.getResponse().getStatus()).as("profile=" + profile).isEqualTo(422);
            assertThat(texts(body(r), "error-profile")).hasSize(1).allSatisfy(s -> assertThat(s).isNotBlank());
            assertThat(count()).isEqualTo(before);
        }
    }

    @Test
    @Tag("AC-2e")
    void AC_2e_several_invalid_fields_show_one_message_each_and_keep_the_submitted_values() throws Exception {
        MvcResult r = perform(form("  ", "2026-03-03", "2026-03-01", "burstein", "abc"));
        String html = body(r);

        assertThat(r.getResponse().getStatus()).isEqualTo(422);
        for (String f : new String[] {"name", "endDate", "rounds"}) {
            assertThat(texts(html, "error-" + f)).as(f).hasSize(1);
        }
        assertThat(texts(html, "error-profile")).isEmpty();
        assertThat(inputValue(html, "name")).isEqualTo("  ");
        assertThat(inputValue(html, "startDate")).isEqualTo("2026-03-03");
        assertThat(inputValue(html, "endDate")).isEqualTo("2026-03-01");
        assertThat(inputValue(html, "rounds")).isEqualTo("abc");
        assertThat(html).containsPattern("<option[^>]*value=\"burstein\"[^>]*selected");
    }

    // ---- AC-3

    @Test
    @Tag("AC-3")
    void AC_3_home_lists_the_tournament_with_dates_profile_rounds_and_preparing() throws Exception {
        perform(form("Listed Open", "2026-03-01", "2026-03-03", "burstein", "7"));

        String html = body(perform(get("/")));
        int i = texts(html, "tournament-name").indexOf("Listed Open");
        assertThat(i).isGreaterThanOrEqualTo(0);
        assertThat(texts(html, "tournament-dates").get(i)).contains("2026-03-01").contains("2026-03-03");
        assertThat(texts(html, "tournament-profile").get(i)).contains("Burstein System").contains("Edition 2023");
        assertThat(texts(html, "tournament-rounds").get(i)).isEqualTo("7");
        assertThat(texts(html, "tournament-state").get(i)).isEqualTo("Preparing");
    }

    @Test
    @Tag("AC-3")
    void AC_3_the_stored_lifecycle_is_preparing_and_the_newest_is_listed_first() throws Exception {
        perform(valid("Older Cup"));
        perform(valid("Newer Cup"));

        assertThat(repository.findAllNewestFirst()).isNotEmpty();
        assertThat(repository.findAllNewestFirst().get(0).name().value()).isEqualTo("Newer Cup");
        assertThat(repository.findAllNewestFirst().get(0).lifecycle()).isEqualTo(Lifecycle.PREPARING);
        List<String> names = texts(body(perform(get("/"))), "tournament-name");
        assertThat(names.indexOf("Newer Cup")).isGreaterThanOrEqualTo(0).isLessThan(names.indexOf("Older Cup"));
    }

    // ---- AC-4

    @Test
    @Tag("AC-4")
    void AC_4_creation_adds_one_log_entry_with_the_clock_instant_and_rejection_adds_none() throws Exception {
        int before = log.entries().size();
        perform(form("", "2026-03-01", "2026-03-03", "dutch", "5"));
        assertThat(log.entries()).hasSize(before);

        perform(valid("Logged Cup"));

        assertThat(log.entries()).hasSize(before + 1);
        assertThat(log.entries().get(before).at()).isEqualTo(NOW);
        assertThat(log.entries().get(before).description().toLowerCase()).contains("created");
    }

    // ---- AC-5a

    @Test
    @Tag("AC-5a")
    void AC_5a_htmx_success_returns_the_list_fragment_without_layout_or_redirect() throws Exception {
        MvcResult r = perform(valid("Htmx Cup").header("HX-Request", "true"));
        String html = body(r);

        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        assertThat(r.getResponse().getHeader("Location")).isNull();
        assertThat(html).doesNotContain("<html").doesNotContain("<title>");
        assertThat(texts(html, "tournament-name")).contains("Htmx Cup");
        assertThat(texts(html, "tournament-state")).contains("Preparing");
    }

    @Test
    @Tag("AC-5a")
    void AC_5a_htmx_errors_return_the_form_fragment_with_the_messages() throws Exception {
        MvcResult r = perform(form("", "2026-03-01", "2026-03-03", "dutch", "0").header("HX-Request", "true"));
        String html = body(r);

        assertThat(r.getResponse().getStatus()).isEqualTo(422);
        assertThat(html).doesNotContain("<html").doesNotContain("<title>");
        assertThat(html).containsPattern("<input[^>]*name=\"name\"");
        assertThat(texts(html, "error-name")).hasSize(1);
        assertThat(texts(html, "error-rounds")).hasSize(1);
    }

    // ---- AC-5b

    @Test
    @Tag("AC-5b")
    void AC_5b_plain_post_success_answers_303_to_the_home_page() throws Exception {
        MvcResult r = perform(valid("Plain Cup"));

        assertThat(r.getResponse().getStatus()).isEqualTo(303);
        assertThat(r.getResponse().getHeader("Location")).isEqualTo("/");
        assertThat(texts(body(perform(get("/"))), "tournament-name")).contains("Plain Cup");
    }

    @Test
    @Tag("AC-5b")
    void AC_5b_plain_post_with_errors_returns_the_full_page() throws Exception {
        MvcResult r = perform(form("", "2026-03-01", "2026-03-03", "dutch", "5"));
        String html = body(r);

        assertThat(r.getResponse().getStatus()).isEqualTo(422);
        assertThat(html).contains("<html").contains("<title>Arbiter</title>");
        assertThat(html).containsPattern("<input[^>]*name=\"name\"");
        assertThat(texts(html, "error-name")).hasSize(1);
    }
}

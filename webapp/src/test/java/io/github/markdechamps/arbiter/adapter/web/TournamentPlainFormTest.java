package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.ProfileOption;
import io.github.markdechamps.arbiter.domain.ProfileId;
import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSelect;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Plain form post: HtmlUnit with JavaScript off, redirects not followed so the 303 can be seen. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TournamentPlainFormTest {

    @TestConfiguration
    static class Doubles {
        @Bean
        @Primary
        ProfileCatalogue testCatalogue() {
            return () -> List.of(new ProfileOption(new ProfileId("dutch"), "Dutch System", "Edition 2017"));
        }
    }

    @LocalServerPort
    int port;

    private WebClient client() {
        WebClient c = new WebClient();
        c.getOptions().setJavaScriptEnabled(false);
        c.getOptions().setRedirectEnabled(false);
        c.getOptions().setThrowExceptionOnFailingStatusCode(false);
        c.getOptions().setCssEnabled(false);
        return c;
    }

    private HtmlPage submit(WebClient c, String name, String start, String end, String rounds) throws Exception {
        HtmlPage page = c.getPage("http://localhost:" + port + "/tournaments/new");
        assertThat(page.getWebResponse().getStatusCode()).as("GET /tournaments/new").isEqualTo(200);
        HtmlForm form = page.getFirstByXPath("//form[.//*[@name='name']]");
        ((HtmlInput) form.getInputByName("name")).setValue(name);
        ((HtmlInput) form.getInputByName("startDate")).setValue(start);
        ((HtmlInput) form.getInputByName("endDate")).setValue(end);
        ((HtmlInput) form.getInputByName("rounds")).setValue(rounds);
        ((HtmlSelect) form.getSelectByName("profile")).setSelectedAttribute("dutch", true);
        HtmlButton submit = form.getFirstByXPath(".//button[@type='submit']");
        return submit.click();
    }

    @Test
    @Tag("AC-5b")
    void AC_5b_valid_post_answers_303_to_home_where_the_tournament_is_listed() throws Exception {
        try (WebClient c = client()) {
            HtmlPage response = submit(c, "Plain Spring", "2026-03-01", "2026-03-03", "5");

            assertThat(response.getWebResponse().getStatusCode()).isEqualTo(303);
            assertThat(response.getWebResponse().getResponseHeaderValue("Location")).endsWith("/");
            HtmlPage home = c.getPage("http://localhost:" + port + "/");
            assertThat(home.asNormalizedText()).contains("Plain Spring").contains("Preparing");
        }
    }

    @Test
    @Tag("AC-5b")
    void AC_5b_invalid_post_returns_the_full_page_with_form_messages_and_kept_values() throws Exception {
        try (WebClient c = client()) {
            HtmlPage response = submit(c, "  ", "2026-03-01", "2026-03-03", "abc");

            assertThat(response.getWebResponse().getStatusCode()).isEqualTo(422);
            assertThat(response.getTitleText()).isEqualTo("Arbiter");
            assertThat(response.getElementsByName("name")).isNotEmpty();
            assertThat(response.getByXPath("//*[@data-testid='error-name']")).hasSize(1);
            assertThat(response.getByXPath("//*[@data-testid='error-rounds']")).hasSize(1);
            assertThat(((HtmlInput) response.getElementsByName("rounds").get(0)).getValue()).isEqualTo("abc");
            assertThat(((HtmlInput) response.getElementsByName("startDate").get(0)).getValue())
                    .isEqualTo("2026-03-01");
        }
    }
}

package io.github.markdechamps.arbiter.adapter.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HomeControllerTest {

    @LocalServerPort
    int port;

    private HttpResponse<String> getHome() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/")).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @Tag("SKELETON-2")
    void SKELETON_2_home_is_public_html_rendered_with_a_shadleaf_card() throws Exception {
        HttpResponse<String> response = getHome();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(v -> assertThat(v)
                .startsWith("text/html"));
        assertThat(response.body()).contains("data-testid=\"home-card\"").contains("<title>Arbiter</title>");
    }

    @Test
    @Tag("SKELETON-3")
    void SKELETON_3_home_card_shows_the_library_version() throws Exception {
        assertThat(getHome().body()).containsPattern("(?s)data-testid=\"home-card\".*0\\.1\\.0-SNAPSHOT");
    }

    @Test
    @Tag("SKELETON-5")
    void SKELETON_5_home_page_title_is_exactly_arbiter_and_card_is_present() throws Exception {
        assertThat(getHome().body()).containsPattern("<title>Arbiter</title>").contains("data-testid=\"home-card\"");
    }

    @Test
    @Tag("SKELETON-7")
    void SKELETON_7_home_needs_no_login_and_offers_no_tournament_feature() throws Exception {
        HttpResponse<String> response = getHome();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("WWW-Authenticate")).isEmpty();
        assertThat(response.body().toLowerCase()).doesNotContain("type=\"password\"", "login", "<form");
    }
}

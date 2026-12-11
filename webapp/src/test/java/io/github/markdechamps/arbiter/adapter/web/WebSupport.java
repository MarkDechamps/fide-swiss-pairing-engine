package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.arbiter.support.Fixtures;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Plain HTTP access to the running app, following redirects like a browser. */
final class WebSupport {
    private final int port;
    private final HttpClient client =
            HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    WebSupport(int port) {
        this.port = port;
    }

    static void reseed(Fixtures.InMemoryRepository repository, Fixtures.CountingEngine engine, int players) {
        repository.save(Fixtures.preparingLog(players));
        engine.reset();
    }

    static void reseed(Fixtures.InMemoryRepository repository, Fixtures.CountingEngine engine, TournamentLog log) {
        repository.save(log);
        engine.reset();
    }

    String get(String path) throws Exception {
        return client.send(
                        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                        HttpResponse.BodyHandlers.ofString())
                .body();
    }

    int status(String path) throws Exception {
        return client.send(
                        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                        HttpResponse.BodyHandlers.ofString())
                .statusCode();
    }

    /** Posts a form and returns the body of the page the app answers with. */
    String post(String path, String... keyValues) throws Exception {
        Map<String, String> form = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            form.put(keyValues[i], keyValues[i + 1]);
        }
        String body = form.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return client.send(
                        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                                .header("Content-Type", "application/x-www-form-urlencoded")
                                .POST(HttpRequest.BodyPublishers.ofString(body))
                                .build(),
                        HttpResponse.BodyHandlers.ofString())
                .body();
    }

    /** The text of every element carrying the given data-testid, in page order. */
    static List<String> texts(String html, String testId) {
        List<String> found = new ArrayList<>();
        Matcher m = Pattern.compile("data-testid=\"" + Pattern.quote(testId) + "\"[^>]*>([^<]*)<").matcher(html);
        while (m.find()) {
            found.add(m.group(1).trim());
        }
        return found;
    }

    /** The data-type of every Tournament Log entry on the log page, in page order. */
    static List<String> logTypes(String html) {
        List<String> types = new ArrayList<>();
        Matcher tag = Pattern.compile("<[^>]*data-testid=\"log-entry\"[^>]*>").matcher(html);
        while (tag.find()) {
            Matcher type = Pattern.compile("data-type=\"([A-Z_]+)\"").matcher(tag.group());
            if (type.find()) {
                types.add(type.group(1));
            }
        }
        return types;
    }
}

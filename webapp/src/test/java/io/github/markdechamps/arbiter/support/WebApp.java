package io.github.markdechamps.arbiter.support;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.fideswiss.standings.TieBreakList;
import io.github.markdechamps.fideswiss.tournament.NumberOfRounds;
import io.github.markdechamps.fideswiss.tournament.Participant;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import io.github.markdechamps.fideswiss.tournament.Profiles;
import io.github.markdechamps.fideswiss.tournament.Rating;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import io.github.markdechamps.fideswiss.tournament.Name;
import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Drives the running app over HTTP and seeds tournaments through the repository port.
 *
 * <p>Routes assumed: GET /tournaments/{id}, GET /tournaments/{id}/rounds/{r}, POST /tournaments/{id}/rounds (pairs the
 * next round), POST /tournaments/{id}/rounds/{r}/boards/{b}/result (form field "result" holds the short code),
 * GET /tournaments/{id}/log, /standings and /trf.
 */
public final class WebApp {
    private final int port;
    private final TournamentRepository repository;
    private final HttpClient client = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public WebApp(int port, TournamentRepository repository) {
        this.port = port;
        this.repository = repository;
    }

    public TournamentRepository repository() {
        return repository;
    }

    /** A tournament with the given number of players, nobody paired yet. */
    public TournamentId seed(int players, int rounds) {
        return repository.add(Tournament.of(participants(players), NumberOfRounds.of(rounds)));
    }

    public TournamentId seed(int players, int rounds, String tieBreaks) {
        var settings = Profiles.individualSwiss(NumberOfRounds.of(rounds)).with(TieBreakList.parse(tieBreaks));
        return repository.add(Tournament.of(settings, participants(players)));
    }

    public static List<Participant> participants(int count) {
        List<Participant> participants = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            participants.add(Participant.of(
                    ParticipantId.of(Integer.toString(i)), Name.of("Player " + i), Rating.of(2400 - 50 * i)));
        }
        return participants;
    }

    public HttpResponse<String> get(String path) {
        return send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build());
    }

    public HttpResponse<String> post(String path, Map<String, String> form) {
        String body = form.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    public HttpResponse<String> pairNextRound(TournamentId id) {
        return post("/tournaments/" + id.value() + "/rounds", Map.of());
    }

    public HttpResponse<String> enterResult(TournamentId id, int round, int board, String code) {
        return post(
                "/tournaments/" + id.value() + "/rounds/" + round + "/boards/" + board + "/result",
                Map.of("result", code));
    }

    public String roundPage(TournamentId id, int round) {
        return get("/tournaments/" + id.value() + "/rounds/" + round).body();
    }

    public String tournamentPage(TournamentId id) {
        return get("/tournaments/" + id.value()).body();
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}

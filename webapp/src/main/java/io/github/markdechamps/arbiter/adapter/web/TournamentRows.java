package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.ListTournaments;
import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.ProfileOption;
import io.github.markdechamps.arbiter.application.RunTournament;
import java.util.List;
import org.springframework.stereotype.Component;

/** Turns the listed Tournaments into display rows for the home page. */
@Component
public class TournamentRows {
    public record Row(String id, boolean running, String name, String dates, String profile, int rounds, String state) {}

    private final ListTournaments listTournaments;
    private final ProfileCatalogue catalogue;
    private final RunTournament run;

    public TournamentRows(ListTournaments listTournaments, ProfileCatalogue catalogue, RunTournament run) {
        this.run = run;
        this.listTournaments = listTournaments;
        this.catalogue = catalogue;
    }

    public List<Row> all() {
        List<ProfileOption> profiles = catalogue.profiles();
        return listTournaments.execute().stream()
                .map(t -> new Row(
                        t.id().value().toString(),
                        run.exists(t.id()),
                        t.name().value(),
                        t.dates().start() + " to " + t.dates().end(),
                        profiles.stream()
                                .filter(p -> p.id().equals(t.profileId()))
                                .findFirst()
                                .map(p -> p.system() + " " + p.edition())
                                .orElse(t.profileId().value()),
                        t.rounds().value(),
                        "Preparing"))
                .toList();
    }
}

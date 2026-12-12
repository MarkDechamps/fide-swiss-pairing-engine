package io.github.markdechamps.arbiter.application;

import java.time.Clock;
import java.util.Map;

public class CreateTournament {
    public CreateTournament(
            ProfileCatalogue catalogue, TournamentRepository repository, TournamentLog log, Clock clock) {}

    public CreateTournamentResult execute(CreateTournamentCommand command) {
        return new CreateTournamentResult(null, Map.of());
    }
}

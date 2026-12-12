package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.List;

public class ListTournaments {
    public ListTournaments(TournamentRepository repository) {}

    public List<Tournament> execute() {
        return List.of();
    }
}

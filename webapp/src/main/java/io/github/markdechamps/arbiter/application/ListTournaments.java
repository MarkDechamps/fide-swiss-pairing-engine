package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.List;

public class ListTournaments {
    private final TournamentRepository repository;

    public ListTournaments(TournamentRepository repository) {
        this.repository = repository;
    }

    public List<Tournament> execute() {
        return repository.findAllNewestFirst();
    }
}

package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.TournamentLog;

/** Reads the Tournament Log, from which everything the arbiter sees is derived. */
public class ViewTournament {
    private final TournamentRepository repository;

    public ViewTournament(TournamentRepository repository) {
        this.repository = repository;
    }

    public TournamentLog execute() {
        return repository.load();
    }
}

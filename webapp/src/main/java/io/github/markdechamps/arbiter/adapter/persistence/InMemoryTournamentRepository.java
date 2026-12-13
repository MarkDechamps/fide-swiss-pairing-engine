package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentLog;

/** Keeps the Tournament Log of the one tournament in memory. */
public class InMemoryTournamentRepository implements TournamentRepository {
    private volatile TournamentLog log;

    public InMemoryTournamentRepository(TournamentLog log) {
        this.log = log;
    }

    @Override
    public TournamentLog load() {
        return log;
    }

    @Override
    public void save(TournamentLog log) {
        this.log = log;
    }
}

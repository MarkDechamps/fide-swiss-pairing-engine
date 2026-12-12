package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.domain.Tournament;

/** Holds the one current Tournament, a Preparing one at start-up. */
public class InMemoryTournamentAdapter implements TournamentPort {
    private volatile Tournament current = Tournament.preparing();

    @Override
    public Tournament current() {
        return current;
    }

    @Override
    public void save(Tournament tournament) {
        current = tournament;
    }
}

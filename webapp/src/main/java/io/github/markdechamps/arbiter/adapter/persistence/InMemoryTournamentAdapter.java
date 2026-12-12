package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.domain.Tournament;

/** Holds the one current Tournament, a Preparing one at start-up. */
public class InMemoryTournamentAdapter implements TournamentPort {
    @Override
    public Tournament current() {
        return Tournament.preparing();
    }

    @Override
    public void save(Tournament tournament) {}
}

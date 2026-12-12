package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Tournament;

public interface TournamentPort {
    Tournament current();

    void save(Tournament tournament);
}

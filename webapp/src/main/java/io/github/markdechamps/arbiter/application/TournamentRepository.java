package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.TournamentLog;

/** Outbound port: stores the Tournament Log of the one tournament the app runs. */
public interface TournamentRepository {
    TournamentLog load();

    void save(TournamentLog log);
}

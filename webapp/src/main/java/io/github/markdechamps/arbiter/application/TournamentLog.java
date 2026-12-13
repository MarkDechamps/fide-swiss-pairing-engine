package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import java.util.List;

public interface TournamentLog {
    void append(TournamentLogEntry entry);

    List<TournamentLogEntry> entries();

    /** A log that keeps nothing, for callers that do not record to the port. */
    static TournamentLog discarding() {
        return new TournamentLog() {
            @Override
            public void append(TournamentLogEntry entry) {}

            @Override
            public List<TournamentLogEntry> entries() {
                return List.of();
            }
        };
    }
}

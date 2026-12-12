package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import java.util.List;

public interface TournamentLog {
    void append(TournamentLogEntry entry);

    List<TournamentLogEntry> entries();
}

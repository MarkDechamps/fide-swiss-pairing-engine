package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentLog;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InMemoryTournamentLog implements TournamentLog {
    @Override
    public void append(TournamentLogEntry entry) {}

    @Override
    public List<TournamentLogEntry> entries() {
        return List.of();
    }
}

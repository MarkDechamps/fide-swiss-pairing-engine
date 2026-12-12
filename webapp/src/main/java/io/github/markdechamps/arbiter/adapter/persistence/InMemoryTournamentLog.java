package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentLog;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class InMemoryTournamentLog implements TournamentLog {
    private final List<TournamentLogEntry> entries = new CopyOnWriteArrayList<>();

    @Override
    public void append(TournamentLogEntry entry) {
        entries.add(entry);
    }

    @Override
    public List<TournamentLogEntry> entries() {
        return List.copyOf(entries);
    }
}

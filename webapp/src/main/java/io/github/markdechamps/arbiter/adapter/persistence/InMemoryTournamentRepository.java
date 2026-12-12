package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class InMemoryTournamentRepository implements TournamentRepository {
    private final List<Tournament> tournaments = new CopyOnWriteArrayList<>();

    @Override
    public void save(Tournament tournament) {
        tournaments.add(tournament);
    }

    @Override
    public List<Tournament> findAllNewestFirst() {
        return tournaments.reversed();
    }
}

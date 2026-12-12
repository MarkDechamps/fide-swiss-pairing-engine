package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InMemoryTournamentRepository implements TournamentRepository {
    @Override
    public void save(Tournament tournament) {}

    @Override
    public List<Tournament> findAllNewestFirst() {
        return List.of();
    }
}

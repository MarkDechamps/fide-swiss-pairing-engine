package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Holds every Tournament in memory. The current Tournament is the newest one, so Players are registered on the
 * Tournament the arbiter created. When none exists yet, a Preparing Tournament stands in.
 */
@Component
public class InMemoryTournamentAdapter implements TournamentPort, TournamentRepository {
    private final List<Tournament> tournaments = new ArrayList<>();

    @Override
    public synchronized Tournament current() {
        if (tournaments.isEmpty()) {
            tournaments.add(Tournament.preparing());
        }
        return tournaments.getLast();
    }

    @Override
    public synchronized void save(Tournament tournament) {
        for (int i = 0; i < tournaments.size(); i++) {
            Tournament held = tournaments.get(i);
            if (held == tournament || (held.id() != null && held.id().equals(tournament.id()))) {
                tournaments.set(i, tournament);
                return;
            }
        }
        if (tournament.id() != null) {
            // Players registered before any Tournament existed move onto the first real one.
            tournaments.removeIf(held -> {
                if (held.id() != null) {
                    return false;
                }
                tournament.adoptLog(held.log());
                return held.lifecycle() == Lifecycle.PREPARING;
            });
        }
        tournaments.add(tournament);
    }

    @Override
    public synchronized List<Tournament> findAllNewestFirst() {
        return tournaments.reversed().stream().filter(t -> t.id() != null).toList();
    }
}

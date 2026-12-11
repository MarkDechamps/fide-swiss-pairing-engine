package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Scaffolding stub: a plain map so the tests can seed tournaments. */
public class InMemoryTournamentAdapter implements TournamentRepository {
    private final Map<TournamentId, Tournament> tournaments = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    public TournamentId add(Tournament tournament) {
        TournamentId id = new TournamentId(Integer.toString(sequence.incrementAndGet()));
        tournaments.put(id, tournament);
        return id;
    }

    @Override
    public Optional<Tournament> find(TournamentId id) {
        return Optional.ofNullable(tournaments.get(id));
    }
}

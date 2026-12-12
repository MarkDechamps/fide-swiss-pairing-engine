package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.PendingRound;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Keeps everything in memory; nothing survives a restart. */
public class InMemoryTournamentAdapter implements TournamentRepository {
    private final Map<TournamentId, Tournament> tournaments = new ConcurrentHashMap<>();
    private final Map<TournamentId, String> names = new ConcurrentHashMap<>();
    private final Map<TournamentId, PendingRound> pending = new ConcurrentHashMap<>();
    private final Map<TournamentId, List<CorrectionLogEntry>> logs = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    public TournamentId add(Tournament tournament) {
        TournamentId id = new TournamentId(Integer.toString(sequence.incrementAndGet()));
        tournaments.put(id, tournament);
        names.put(id, "Tournament " + id.value());
        return id;
    }

    @Override
    public Optional<Tournament> find(TournamentId id) {
        return Optional.ofNullable(tournaments.get(id));
    }

    @Override
    public void replace(TournamentId id, Tournament tournament) {
        tournaments.put(id, tournament);
    }

    @Override
    public String name(TournamentId id) {
        return names.getOrDefault(id, "");
    }

    @Override
    public void rename(TournamentId id, String name) {
        names.put(id, name);
    }

    @Override
    public Optional<PendingRound> pending(TournamentId id) {
        return Optional.ofNullable(pending.get(id));
    }

    @Override
    public void setPending(TournamentId id, PendingRound round) {
        pending.put(id, round);
    }

    @Override
    public void clearPending(TournamentId id) {
        pending.remove(id);
    }

    @Override
    public List<CorrectionLogEntry> log(TournamentId id) {
        return List.copyOf(logs.getOrDefault(id, List.of()));
    }

    @Override
    public void appendLog(TournamentId id, CorrectionLogEntry entry) {
        logs.computeIfAbsent(id, k -> new CopyOnWriteArrayList<>()).add(entry);
    }
}

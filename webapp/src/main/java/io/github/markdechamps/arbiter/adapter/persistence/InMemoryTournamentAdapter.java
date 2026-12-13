package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.PendingRound;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.UUID;

/** Keeps everything in memory; nothing survives a restart. */
public class InMemoryTournamentAdapter implements TournamentRepository {
    private final Map<TournamentId, io.github.markdechamps.fideswiss.tournament.Tournament> tournaments = new ConcurrentHashMap<>();
    private final Map<TournamentId, String> names = new ConcurrentHashMap<>();
    private final Map<TournamentId, PendingRound> pending = new ConcurrentHashMap<>();
    private final Map<TournamentId, List<CorrectionLogEntry>> logs = new ConcurrentHashMap<>();
    private final List<Tournament> listed = new CopyOnWriteArrayList<>();

    @Override
    public void save(Tournament tournament) {
        listed.add(tournament);
    }

    @Override
    public List<Tournament> findAllNewestFirst() {
        return listed.reversed();
    }

    @Override
    public TournamentId add(io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        TournamentId id = new TournamentId(UUID.randomUUID());
        add(id, tournament);
        return id;
    }

    @Override
    public void add(TournamentId id, io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        tournaments.put(id, tournament);
        names.put(id, "Tournament " + id.value());
    }

    @Override
    public Optional<io.github.markdechamps.fideswiss.tournament.Tournament> find(TournamentId id) {
        return Optional.ofNullable(tournaments.get(id));
    }

    @Override
    public void replace(TournamentId id, io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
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

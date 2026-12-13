package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.PendingRound;
import io.github.markdechamps.arbiter.domain.TournamentId;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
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
    private final Map<TournamentId, io.github.markdechamps.fideswiss.tournament.Tournament> library = new ConcurrentHashMap<>();
    private final Map<TournamentId, String> names = new ConcurrentHashMap<>();
    private final Map<TournamentId, PendingRound> pending = new ConcurrentHashMap<>();
    private final Map<TournamentId, List<CorrectionLogEntry>> logs = new ConcurrentHashMap<>();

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

    @Override
    public TournamentId add(io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        TournamentId id = new TournamentId(UUID.randomUUID());
        library.put(id, tournament);
        names.put(id, "Tournament " + id.value());
        return id;
    }

    @Override
    public Optional<io.github.markdechamps.fideswiss.tournament.Tournament> find(TournamentId id) {
        return Optional.ofNullable(library.get(id));
    }

    @Override
    public void replace(TournamentId id, io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        library.put(id, tournament);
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

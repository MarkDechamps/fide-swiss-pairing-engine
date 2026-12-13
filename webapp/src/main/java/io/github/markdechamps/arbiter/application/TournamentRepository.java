package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.PendingRound;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentId;
import java.util.List;
import java.util.Optional;

/**
 * Stores the listed tournaments, and the library tournaments run by the arbiter, with their recorded rounds, the round
 * being entered, their name and their correction log.
 */
public interface TournamentRepository {
    void save(Tournament tournament);

    List<Tournament> findAllNewestFirst();

    // Library tournaments run by the arbiter; a store that only lists tournaments need not support them.
    default TournamentId add(io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        throw new UnsupportedOperationException();
    }

    default void add(TournamentId id, io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        throw new UnsupportedOperationException();
    }

    default Optional<io.github.markdechamps.fideswiss.tournament.Tournament> find(TournamentId id) {
        throw new UnsupportedOperationException();
    }

    default void replace(TournamentId id, io.github.markdechamps.fideswiss.tournament.Tournament tournament) {
        throw new UnsupportedOperationException();
    }

    default String name(TournamentId id) {
        throw new UnsupportedOperationException();
    }

    default void rename(TournamentId id, String name) {
        throw new UnsupportedOperationException();
    }

    default Optional<PendingRound> pending(TournamentId id) {
        throw new UnsupportedOperationException();
    }

    default void setPending(TournamentId id, PendingRound pending) {
        throw new UnsupportedOperationException();
    }

    default void clearPending(TournamentId id) {
        throw new UnsupportedOperationException();
    }

    default List<CorrectionLogEntry> log(TournamentId id) {
        throw new UnsupportedOperationException();
    }

    default void appendLog(TournamentId id, CorrectionLogEntry entry) {
        throw new UnsupportedOperationException();
    }
}

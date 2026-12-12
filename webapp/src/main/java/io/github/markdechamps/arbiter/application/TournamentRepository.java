package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.PendingRound;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.util.List;
import java.util.Optional;

/** Stores the library tournament, with its recorded rounds, the round being entered, its name and its log. */
public interface TournamentRepository {
    TournamentId add(Tournament tournament);

    Optional<Tournament> find(TournamentId id);

    void replace(TournamentId id, Tournament tournament);

    String name(TournamentId id);

    void rename(TournamentId id, String name);

    Optional<PendingRound> pending(TournamentId id);

    void setPending(TournamentId id, PendingRound pending);

    void clearPending(TournamentId id);

    List<CorrectionLogEntry> log(TournamentId id);

    void appendLog(TournamentId id, CorrectionLogEntry entry);
}

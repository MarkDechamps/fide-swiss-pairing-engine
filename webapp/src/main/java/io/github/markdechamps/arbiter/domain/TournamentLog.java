package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import io.github.markdechamps.fideswiss.tournament.TournamentSettings;
import java.util.List;
import java.util.Optional;

/** The ordered record of every Arbiter Action; the Tournament's state is derived from it. Immutable. */
public final class TournamentLog {
    private final Tournament tournament;

    private TournamentLog(Tournament tournament) {
        this.tournament = tournament;
    }

    public static TournamentLog startingFrom(Tournament tournament) {
        return new TournamentLog(tournament);
    }

    public TournamentLog append(LogEntry entry) {
        return this;
    }

    public List<LogEntry> entries() {
        return List.of();
    }

    public Lifecycle lifecycle() {
        return Lifecycle.PREPARING;
    }

    public Optional<RoundState> roundState() {
        return Optional.empty();
    }

    public Optional<ProposedPairing> currentPairing() {
        return Optional.empty();
    }

    public TournamentSettings settings() {
        return tournament.settings();
    }

    public Tournament tournament() {
        return tournament;
    }
}

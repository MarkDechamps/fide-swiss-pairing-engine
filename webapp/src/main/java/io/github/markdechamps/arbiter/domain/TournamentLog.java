package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import io.github.markdechamps.fideswiss.tournament.TournamentSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The ordered record of every Arbiter Action; the Tournament's state is derived from it. Immutable. */
public final class TournamentLog {
    private final Tournament tournament;
    private final List<LogEntry> entries;
    private final Optional<RoundState> roundState;
    private final Optional<ProposedPairing> currentPairing;
    private final boolean published;
    private final boolean hasResults;

    private TournamentLog(Tournament tournament, List<LogEntry> entries) {
        this.tournament = tournament;
        this.entries = List.copyOf(entries);

        Optional<RoundState> state = Optional.empty();
        Optional<ProposedPairing> pairing = Optional.empty();
        boolean everPublished = false;
        boolean results = false;
        for (LogEntry entry : entries) {
            if (entry.pairing().isPresent()) {
                pairing = entry.pairing();
            }
            switch (entry.type()) {
                case ROUND_PUBLISHED -> {
                    state = Optional.of(RoundState.PUBLISHED);
                    everPublished = true;
                }
                case RESULT_ENTERED -> results = true;
                default -> state = Optional.of(RoundState.PROPOSED);
            }
        }
        this.roundState = state;
        this.currentPairing = pairing;
        this.published = everPublished;
        this.hasResults = results;
    }

    public static TournamentLog startingFrom(Tournament tournament) {
        return new TournamentLog(tournament, List.of());
    }

    public TournamentLog append(LogEntry entry) {
        List<LogEntry> appended = new ArrayList<>(entries);
        appended.add(entry);
        return new TournamentLog(tournament, appended);
    }

    /** The same log with other settings; the settings are not an Arbiter Action, so nothing is appended. */
    public TournamentLog withSettings(TournamentSettings settings) {
        return new TournamentLog(Tournament.of(settings, tournament.participants()), entries);
    }

    public List<LogEntry> entries() {
        return entries;
    }

    public Lifecycle lifecycle() {
        return published ? Lifecycle.RUNNING : Lifecycle.PREPARING;
    }

    public Optional<RoundState> roundState() {
        return roundState;
    }

    public Optional<ProposedPairing> currentPairing() {
        return currentPairing;
    }

    public boolean hasResults() {
        return hasResults;
    }

    public TournamentSettings settings() {
        return tournament.settings();
    }

    public Tournament tournament() {
        return tournament;
    }
}

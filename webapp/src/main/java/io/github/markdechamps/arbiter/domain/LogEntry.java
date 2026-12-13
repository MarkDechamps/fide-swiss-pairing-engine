package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.tournament.TournamentSettings;
import java.time.Instant;
import java.util.Optional;

/**
 * One Arbiter Action: its moment, its type, and, where they apply, the reason, the pairing it left and the settings it
 * set.
 */
public record LogEntry(
        Instant at,
        ActionType type,
        Optional<String> reason,
        Optional<ProposedPairing> pairing,
        Optional<TournamentSettings> settings) {

    public LogEntry(Instant at, ActionType type, Optional<String> reason, Optional<ProposedPairing> pairing) {
        this(at, type, reason, pairing, Optional.empty());
    }
}

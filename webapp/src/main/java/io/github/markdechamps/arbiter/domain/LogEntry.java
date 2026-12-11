package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import java.time.Instant;
import java.util.Optional;

/** One Arbiter Action: its moment, its type, and (for pairing actions) the pairing it left and any reason. */
public record LogEntry(Instant at, ActionType type, Optional<String> reason, Optional<ProposedPairing> pairing) {}

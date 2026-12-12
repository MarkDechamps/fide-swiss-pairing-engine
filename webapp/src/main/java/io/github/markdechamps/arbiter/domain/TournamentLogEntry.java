package io.github.markdechamps.arbiter.domain;

import java.time.Instant;

public record TournamentLogEntry(TournamentId tournamentId, Instant at, String description) {}

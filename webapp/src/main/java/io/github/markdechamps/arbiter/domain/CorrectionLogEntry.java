package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.tournament.BoardNumber;
import io.github.markdechamps.fideswiss.tournament.Outcome;
import io.github.markdechamps.fideswiss.tournament.RoundNumber;
import java.time.Instant;

/** An Arbiter Action: the change of a result already entered. */
public record CorrectionLogEntry(Instant at, RoundNumber round, BoardNumber board, Outcome oldResult, Outcome newResult) {}

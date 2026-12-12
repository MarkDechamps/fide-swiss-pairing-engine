package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.Map;

/** Either a created Tournament, or error messages keyed by field name (name, startDate, endDate, profile, rounds). */
public record CreateTournamentResult(Tournament tournament, Map<String, String> errors) {}

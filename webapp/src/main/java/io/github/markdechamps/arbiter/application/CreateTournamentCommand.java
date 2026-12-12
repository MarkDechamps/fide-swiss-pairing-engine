package io.github.markdechamps.arbiter.application;

/** Raw, unvalidated form values. */
public record CreateTournamentCommand(
        String name, String startDate, String endDate, String profile, String rounds) {}

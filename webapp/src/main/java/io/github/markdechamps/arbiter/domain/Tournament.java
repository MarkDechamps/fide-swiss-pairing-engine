package io.github.markdechamps.arbiter.domain;

public record Tournament(
        TournamentId id,
        TournamentName name,
        TournamentDates dates,
        ProfileId profileId,
        Rounds rounds,
        Lifecycle lifecycle) {}

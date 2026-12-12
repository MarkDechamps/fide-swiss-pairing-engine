package io.github.markdechamps.arbiter.domain;

import java.time.LocalDate;

public record TournamentDates(LocalDate start, LocalDate end) {
    public TournamentDates {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must not be before the start date");
        }
    }
}

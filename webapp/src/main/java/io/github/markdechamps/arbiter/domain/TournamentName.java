package io.github.markdechamps.arbiter.domain;

public record TournamentName(String value) {
    public TournamentName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        value = value.strip();
    }
}

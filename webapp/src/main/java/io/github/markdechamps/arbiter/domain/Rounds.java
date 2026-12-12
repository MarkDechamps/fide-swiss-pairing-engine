package io.github.markdechamps.arbiter.domain;

public record Rounds(int value) {
    public Rounds {
        if (value < 1) {
            throw new IllegalArgumentException("Rounds must be at least 1");
        }
    }
}

package io.github.markdechamps.arbiter.domain;

public class RoundHasResultsException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RoundHasResultsException(String message) {
        super(message);
    }
}

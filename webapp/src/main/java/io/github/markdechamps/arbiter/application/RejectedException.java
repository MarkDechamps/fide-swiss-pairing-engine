package io.github.markdechamps.arbiter.application;

/** The request is valid but the tournament is not in a state that allows it. */
public class RejectedException extends RuntimeException {
    public RejectedException(String message) {
        super(message);
    }
}

package io.github.markdechamps.arbiter.domain;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}

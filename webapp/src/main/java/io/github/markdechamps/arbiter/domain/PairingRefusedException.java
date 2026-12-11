package io.github.markdechamps.arbiter.domain;

public class PairingRefusedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PairingRefusedException(String message) {
        super(message);
    }
}

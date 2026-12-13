package io.github.markdechamps.arbiter.application;

public class UnknownResultCodeException extends RuntimeException {
    public UnknownResultCodeException(String code) {
        super("Unknown result code '" + code + "'. Use 1, d, 0, f1, f2, f0, h1, h2 or z.");
    }
}

package io.github.markdechamps.arbiter.domain;

public class SettingsFrozenException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SettingsFrozenException(String message) {
        super(message);
    }
}

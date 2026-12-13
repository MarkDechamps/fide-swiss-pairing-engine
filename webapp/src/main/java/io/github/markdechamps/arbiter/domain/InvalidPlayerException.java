package io.github.markdechamps.arbiter.domain;

import java.util.Map;

/** Player fields were refused; {@link #errors()} maps each field name as the form uses it (name, fideId, ...) to its message. */
public class InvalidPlayerException extends DomainException {
    private final Map<String, String> errors;

    public InvalidPlayerException(String field, String message) {
        this(Map.of(field, message));
    }

    public InvalidPlayerException(Map<String, String> errors) {
        super(String.join("; ", errors.values()));
        this.errors = Map.copyOf(errors);
    }

    public String field() {
        return errors.keySet().iterator().next();
    }

    public Map<String, String> errors() {
        return errors;
    }
}

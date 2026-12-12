package io.github.markdechamps.arbiter.domain;

/** A player field was refused; {@link #field()} names it as the form does (name, fideId, rating, ...). */
public class InvalidPlayerException extends DomainException {
    private final String field;

    public InvalidPlayerException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}

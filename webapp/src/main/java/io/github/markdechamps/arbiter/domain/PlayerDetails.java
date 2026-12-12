package io.github.markdechamps.arbiter.domain;

import java.util.regex.Pattern;

/** The raw entered values of a player; blank optional fields are empty strings. Birth date is ISO (yyyy-MM-dd). */
public record PlayerDetails(
        String name,
        String fideId,
        String rating,
        String title,
        String federation,
        String birthDate,
        String sex,
        String club) {
    private static final Pattern DIGITS = Pattern.compile("[0-9]+");

    /** @throws InvalidPlayerException naming the first refused field */
    void validate() {
        if (name.isBlank()) {
            throw new InvalidPlayerException("name", "Name is required");
        }
        if (!fideId.isEmpty() && !DIGITS.matcher(fideId).matches()) {
            throw new InvalidPlayerException("fideId", "FIDE id must be digits only");
        }
        if (!rating.isEmpty() && !isWholeNumber(rating)) {
            throw new InvalidPlayerException("rating", "Rating must be a whole number, 0 or more");
        }
    }

    private static boolean isWholeNumber(String text) {
        try {
            Integer.parseInt(text);
            return DIGITS.matcher(text).matches();
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

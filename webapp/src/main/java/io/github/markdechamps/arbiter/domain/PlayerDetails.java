package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.tournament.Title;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
    private static final Pattern FEDERATION = Pattern.compile("[A-Z]{3}");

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
        if (!title.isEmpty() && !isTitle(title)) {
            throw new InvalidPlayerException("title", "Title must be GM, IM, WGM, FM, WIM, CM, WFM or WCM");
        }
        if (!federation.isEmpty() && !FEDERATION.matcher(federation).matches()) {
            throw new InvalidPlayerException("federation", "Federation must be three capital letters, e.g. NED");
        }
        if (!birthDate.isEmpty() && !isDate(birthDate)) {
            throw new InvalidPlayerException("birthDate", "Birth date must be a date as yyyy-MM-dd");
        }
        if (!sex.isEmpty() && !sex.equals("M") && !sex.equals("F")) {
            throw new InvalidPlayerException("sex", "Sex must be M or F");
        }
    }

    private static boolean isTitle(String text) {
        try {
            Title.valueOf(text);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static boolean isDate(String text) {
        try {
            LocalDate.parse(text);
            return true;
        } catch (DateTimeParseException e) {
            return false;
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

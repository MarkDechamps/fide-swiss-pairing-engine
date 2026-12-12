package io.github.markdechamps.arbiter.domain;

/** The raw entered values of a player; blank optional fields are empty strings. Birth date is ISO (yyyy-MM-dd). */
public record PlayerDetails(
        String name,
        String fideId,
        String rating,
        String title,
        String federation,
        String birthDate,
        String sex,
        String club) {}

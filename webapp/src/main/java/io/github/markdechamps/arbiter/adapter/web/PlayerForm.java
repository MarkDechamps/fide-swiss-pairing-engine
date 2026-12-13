package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.domain.PlayerDetails;

/** The Players screen form fields; a missing field is an empty string. */
public record PlayerForm(
        String name,
        String fideId,
        String rating,
        String title,
        String federation,
        String birthDate,
        String sex,
        String club) {
    public PlayerForm {
        name = orEmpty(name);
        fideId = orEmpty(fideId);
        rating = orEmpty(rating);
        title = orEmpty(title);
        federation = orEmpty(federation);
        birthDate = orEmpty(birthDate);
        sex = orEmpty(sex);
        club = orEmpty(club);
    }

    static PlayerForm of(PlayerDetails d) {
        return new PlayerForm(d.name(), d.fideId(), d.rating(), d.title(), d.federation(), d.birthDate(), d.sex(), d.club());
    }

    static PlayerForm empty() {
        return new PlayerForm(null, null, null, null, null, null, null, null);
    }

    PlayerDetails toDetails() {
        return new PlayerDetails(name, fideId, rating, title, federation, birthDate, sex, club);
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }
}

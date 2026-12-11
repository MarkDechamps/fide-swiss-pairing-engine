package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.tournament.Outcome;
import java.util.Optional;

/** Scaffolding stub: the short keyboard codes for the nine enterable outcomes. No behaviour yet. */
public final class ResultCode {
    private ResultCode() {}

    public static Optional<Outcome> parse(String code) {
        return Optional.empty();
    }
}

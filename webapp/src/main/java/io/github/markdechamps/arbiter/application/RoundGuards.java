package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.RoundHasResultsException;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.domain.TournamentLog;

/** The preconditions the round use cases share. */
final class RoundGuards {
    private RoundGuards() {}

    static void requireState(TournamentLog log, RoundState expected) {
        if (log.roundState().filter(expected::equals).isEmpty()) {
            throw new IllegalStateException("The round is not " + expected.name().toLowerCase());
        }
    }

    static void requireNoResults(TournamentLog log) {
        if (log.hasResults()) {
            throw new RoundHasResultsException("The round has a result entered");
        }
    }
}

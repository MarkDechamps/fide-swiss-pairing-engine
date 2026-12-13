package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import java.time.Clock;
import java.util.Optional;

/** Turns a Published Round that has no result back into a Proposed Round. */
public class UnpublishRound {
    private final TournamentRepository repository;
    private final Clock clock;

    public UnpublishRound(TournamentRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void execute() {
        TournamentLog log = repository.load();
        RoundGuards.requireNoResults(log);
        RoundGuards.requireState(log, RoundState.PUBLISHED);
        repository.save(log.append(
                new LogEntry(clock.instant(), ActionType.ROUND_UNPUBLISHED, Optional.empty(), log.currentPairing())));
    }
}

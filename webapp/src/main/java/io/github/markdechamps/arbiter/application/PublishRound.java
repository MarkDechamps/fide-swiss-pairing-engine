package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import java.time.Clock;
import java.util.Optional;

/** Makes the Proposed Round a Published Round, which starts the Tournament. */
public class PublishRound {
    private final TournamentRepository repository;
    private final Clock clock;

    public PublishRound(TournamentRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void execute() {
        TournamentLog log = repository.load();
        RoundGuards.requireState(log, RoundState.PROPOSED);
        repository.save(log.append(
                new LogEntry(clock.instant(), ActionType.ROUND_PUBLISHED, Optional.empty(), log.currentPairing())));
    }
}

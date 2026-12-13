package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import java.time.Clock;

/** Pairs an unpublished round again, replacing the Proposed Round. */
public class RepairRound {
    private final TournamentRepository repository;
    private final PairingEngine engine;
    private final Clock clock;

    public RepairRound(TournamentRepository repository, PairingEngine engine, Clock clock) {
        this.repository = repository;
        this.engine = engine;
        this.clock = clock;
    }

    public void execute() {
        TournamentLog log = repository.load();
        RoundGuards.requireNoResults(log);
        RoundGuards.requireState(log, RoundState.PROPOSED);
        repository.save(log.append(RequestPairing.pairingEntry(ActionType.ROUND_REPAIRED, engine, log, clock)));
    }
}

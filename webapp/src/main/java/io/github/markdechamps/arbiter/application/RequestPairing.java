package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.PairingRefusedException;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.tournament.SwissPairingException;
import java.time.Clock;
import java.util.Optional;

/** Asks the library for the pairing of the first round and stores it as a Proposed Round. */
public class RequestPairing {
    private final TournamentRepository repository;
    private final PairingEngine engine;
    private final Clock clock;

    public RequestPairing(TournamentRepository repository, PairingEngine engine, Clock clock) {
        this.repository = repository;
        this.engine = engine;
        this.clock = clock;
    }

    public void execute() {
        TournamentLog log = repository.load();
        if (log.roundState().isPresent()) {
            throw new IllegalStateException("The round is already paired");
        }
        repository.save(log.append(pairingEntry(ActionType.PAIRING_REQUESTED, engine, log, clock)));
    }

    /** The entry that records a fresh pairing from the engine; a pairing the library refuses changes nothing. */
    static LogEntry pairingEntry(ActionType type, PairingEngine engine, TournamentLog log, Clock clock) {
        try {
            ProposedPairing pairing = ProposedPairing.of(engine.pair(log.tournament()));
            return new LogEntry(clock.instant(), type, Optional.empty(), Optional.of(pairing));
        } catch (SwissPairingException e) {
            throw new PairingRefusedException(e.getMessage());
        }
    }
}

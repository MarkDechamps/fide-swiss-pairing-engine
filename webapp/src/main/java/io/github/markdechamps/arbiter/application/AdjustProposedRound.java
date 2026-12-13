package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Acknowledgement;
import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.pairing.PairingCheck;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import java.time.Clock;
import java.util.Optional;

/** Changes a Proposed Round after the library has checked the result; an illegal change needs an Override. */
public class AdjustProposedRound {
    private final TournamentRepository repository;
    private final PairingChecker checker;
    private final Clock clock;

    public AdjustProposedRound(TournamentRepository repository, PairingChecker checker, Clock clock) {
        this.repository = repository;
        this.checker = checker;
        this.clock = clock;
    }

    public AdjustmentResult execute(Adjustment adjustment, Acknowledgement acknowledgement) {
        TournamentLog log = repository.load();
        RoundGuards.requireState(log, RoundState.PROPOSED);
        ProposedPairing adjusted = adjustment.applyTo(log.currentPairing().orElseThrow());
        PairingCheck check = checker.check(log.tournament(), adjusted);

        LogEntry entry;
        if (check.isLegal()) {
            entry = new LogEntry(clock.instant(), adjustment.actionType(), Optional.empty(), Optional.of(adjusted));
        } else if (acknowledgement.permitsOverride()) {
            entry = new LogEntry(
                    clock.instant(), ActionType.OVERRIDE, Optional.of(acknowledgement.reason()), Optional.of(adjusted));
        } else {
            return new AdjustmentResult(false, check);
        }
        repository.save(log.append(entry));
        return new AdjustmentResult(true, check);
    }
}

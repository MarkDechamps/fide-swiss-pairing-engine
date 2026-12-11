package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Acknowledgement;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.fideswiss.pairing.PairingCheck;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class AdjustProposedRound {
    public AdjustProposedRound(TournamentRepository repository, PairingChecker checker, Clock clock) {}

    public AdjustmentResult execute(Adjustment adjustment, Acknowledgement acknowledgement) {
        return new AdjustmentResult(false, new PairingCheck(List.of(), Optional.empty(), List.of()));
    }
}

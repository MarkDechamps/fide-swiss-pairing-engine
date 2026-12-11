package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.fideswiss.pairing.PairingCheck;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.tournament.Tournament;

/** Outbound port: evaluates a proposed pairing of the next round. */
public interface PairingChecker {
    PairingCheck check(Tournament tournament, ProposedPairing proposed);
}

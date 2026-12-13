package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.PairingChecker;
import io.github.markdechamps.arbiter.application.PairingEngine;
import io.github.markdechamps.fideswiss.pairing.PairingCheck;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.pairing.RoundPairing;
import io.github.markdechamps.fideswiss.tournament.Tournament;

/** Pairs and checks rounds with the library. */
public class LibraryPairing implements PairingEngine, PairingChecker {
    @Override
    public RoundPairing pair(Tournament tournament) {
        return tournament.pairNextRound();
    }

    @Override
    public PairingCheck check(Tournament tournament, ProposedPairing proposed) {
        return tournament.check(proposed);
    }
}

package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.fideswiss.pairing.RoundPairing;
import io.github.markdechamps.fideswiss.tournament.Tournament;

/** Outbound port: pairs the next round of a tournament. */
public interface PairingEngine {
    RoundPairing pair(Tournament tournament);
}

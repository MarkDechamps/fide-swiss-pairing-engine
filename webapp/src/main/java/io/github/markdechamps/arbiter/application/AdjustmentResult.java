package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.fideswiss.pairing.PairingCheck;

public record AdjustmentResult(boolean applied, PairingCheck check) {}

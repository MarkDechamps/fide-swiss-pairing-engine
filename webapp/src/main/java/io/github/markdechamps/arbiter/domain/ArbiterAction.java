package io.github.markdechamps.arbiter.domain;

import java.time.Instant;

public sealed interface ArbiterAction {
    Instant at();

    Player player();

    record PlayerRegistered(Instant at, Player player) implements ArbiterAction {}

    record PlayerEdited(Instant at, Player player) implements ArbiterAction {}

    record PlayerRemoved(Instant at, Player player) implements ArbiterAction {}
}

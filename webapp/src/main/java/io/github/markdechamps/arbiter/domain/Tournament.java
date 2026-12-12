package io.github.markdechamps.arbiter.domain;

import java.time.Instant;
import java.util.List;

public class Tournament {
    public static Tournament preparing() {
        return new Tournament();
    }

    public static Tournament inLifecycle(Lifecycle lifecycle) {
        return new Tournament();
    }

    /** A tournament in the given lifecycle whose players are the replay of the log. */
    public static Tournament inLifecycle(Lifecycle lifecycle, List<ArbiterAction> log) {
        return new Tournament();
    }

    public static Tournament replay(List<ArbiterAction> log) {
        return new Tournament();
    }

    public Lifecycle lifecycle() {
        return null;
    }

    public void register(PlayerDetails details, Instant at) {}

    public void edit(int playerId, PlayerDetails details, Instant at) {}

    public void remove(int playerId, Instant at) {}

    /** Ordered by rating descending, then name ascending; unrated last. */
    public List<Player> players() {
        return List.of();
    }

    public List<ArbiterAction> log() {
        return List.of();
    }
}

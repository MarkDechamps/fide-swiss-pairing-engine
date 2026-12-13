package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerEdited;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRegistered;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRemoved;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Thread-safe: the in-memory adapter shares one instance, so state-changing and reading methods are synchronized. A Tournament: its Lifecycle and its Tournament Log. The Players are the replay of the log. */
public class Tournament {
    private static final Comparator<Player> LISTING_ORDER = Comparator.comparing(
                    (Player p) -> p.details().rating().isEmpty())
            .thenComparing(p -> p.details().rating().isEmpty() ? 0 : -Integer.parseInt(p.details().rating()))
            .thenComparing(p -> p.details().name(), String.CASE_INSENSITIVE_ORDER)
            .thenComparingInt(Player::id);

    private final TournamentId id;
    private final TournamentName name;
    private final TournamentDates dates;
    private final ProfileId profileId;
    private final Rounds rounds;
    private final Lifecycle lifecycle;
    private final List<ArbiterAction> log;

    /** A newly created Tournament with no Players. */
    public Tournament(
            TournamentId id,
            TournamentName name,
            TournamentDates dates,
            ProfileId profileId,
            Rounds rounds,
            Lifecycle lifecycle) {
        this(id, name, dates, profileId, rounds, lifecycle, List.of());
    }

    private Tournament(
            TournamentId id,
            TournamentName name,
            TournamentDates dates,
            ProfileId profileId,
            Rounds rounds,
            Lifecycle lifecycle,
            List<ArbiterAction> log) {
        this.id = id;
        this.name = name;
        this.dates = dates;
        this.profileId = profileId;
        this.rounds = rounds;
        this.lifecycle = lifecycle;
        this.log = new ArrayList<>(log);
    }

    private Tournament(Lifecycle lifecycle, List<ArbiterAction> log) {
        this(null, null, null, null, null, lifecycle, log);
    }

    public static Tournament preparing() {
        return inLifecycle(Lifecycle.PREPARING);
    }

    public static Tournament inLifecycle(Lifecycle lifecycle) {
        return new Tournament(lifecycle, List.of());
    }

    /** A tournament in the given lifecycle whose players are the replay of the log. */
    public static Tournament inLifecycle(Lifecycle lifecycle, List<ArbiterAction> log) {
        return new Tournament(lifecycle, log);
    }

    public static Tournament replay(List<ArbiterAction> log) {
        return inLifecycle(Lifecycle.PREPARING, log);
    }

    public TournamentId id() {
        return id;
    }

    public TournamentName name() {
        return name;
    }

    public TournamentDates dates() {
        return dates;
    }

    public ProfileId profileId() {
        return profileId;
    }

    public Rounds rounds() {
        return rounds;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public synchronized ArbiterAction register(PlayerDetails details, Instant at) {
        requirePreparing();
        details.validate();
        requireFideIdFree(details, -1);
        var action = new PlayerRegistered(at, new Player(nextId(), details));
        log.add(action);
        return action;
    }

    public synchronized ArbiterAction edit(int playerId, PlayerDetails details, Instant at) {
        requirePreparing();
        requirePlayer(playerId);
        details.validate();
        requireFideIdFree(details, playerId);
        var action = new PlayerEdited(at, new Player(playerId, details));
        log.add(action);
        return action;
    }

    public synchronized ArbiterAction remove(int playerId, Instant at) {
        requirePreparing();
        var action = new PlayerRemoved(at, requirePlayer(playerId));
        log.add(action);
        return action;
    }

    /** Takes over the Arbiter Actions logged on a stand-in Tournament, when this one has none of its own. */
    public synchronized void adoptLog(List<ArbiterAction> actions) {
        if (log.isEmpty()) {
            log.addAll(actions);
        }
    }

    /** Ordered by rating descending, then name ascending; unrated last. */
    public synchronized List<Player> players() {
        return roster().values().stream().sorted(LISTING_ORDER).toList();
    }

    public synchronized List<ArbiterAction> log() {
        return List.copyOf(log);
    }

    private Map<Integer, Player> roster() {
        Map<Integer, Player> roster = new LinkedHashMap<>();
        for (ArbiterAction action : log) {
            switch (action) {
                case PlayerRegistered a -> roster.put(a.player().id(), a.player());
                case PlayerEdited a -> roster.put(a.player().id(), a.player());
                case PlayerRemoved a -> roster.remove(a.player().id());
            }
        }
        return roster;
    }

    private int nextId() {
        return (int) log.stream().filter(PlayerRegistered.class::isInstance).count() + 1;
    }

    private void requirePreparing() {
        if (lifecycle != Lifecycle.PREPARING) {
            throw new TournamentNotPreparingException("Players can only change while the Tournament is Preparing");
        }
    }

    private Player requirePlayer(int playerId) {
        return Optional.ofNullable(roster().get(playerId))
                .orElseThrow(() -> new DomainException("No player with id " + playerId));
    }

    private void requireFideIdFree(PlayerDetails details, int ownId) {
        if (details.fideId().isEmpty()) {
            return;
        }
        boolean taken = roster().values().stream()
                .anyMatch(p -> p.id() != ownId && p.details().fideId().equals(details.fideId()));
        if (taken) {
            throw new InvalidPlayerException("fideId", "Another player has this FIDE id");
        }
    }
}

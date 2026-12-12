package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ArbiterAction;
import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;

public class RegisterPlayer {
    private final TournamentPort tournaments;
    private final ClockPort clock;
    private final TournamentLog log;

    public RegisterPlayer(TournamentPort tournaments, ClockPort clock) {
        this(tournaments, clock, TournamentLog.discarding());
    }

    /** Also records each accepted action on the Tournament Log port. */
    public RegisterPlayer(TournamentPort tournaments, ClockPort clock, TournamentLog log) {
        this.tournaments = tournaments;
        this.clock = clock;
        this.log = log;
    }

    public void execute(PlayerDetails details) {
        Tournament tournament = tournaments.current();
        tournament.register(details, clock.now());
        tournaments.save(tournament);
        ArbiterAction action = tournament.log().getLast();
        log.append(new TournamentLogEntry(tournament.id(), action.at(), "PlayerRegistered: %s".formatted(action.player().details().name())));
    }
}

package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ArbiterAction;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;

public class RemovePlayer {
    private final TournamentPort tournaments;
    private final ClockPort clock;
    private final TournamentLog log;

    public RemovePlayer(TournamentPort tournaments, ClockPort clock) {
        this(tournaments, clock, TournamentLog.discarding());
    }

    /** Also records each accepted action on the Tournament Log port. */
    public RemovePlayer(TournamentPort tournaments, ClockPort clock, TournamentLog log) {
        this.tournaments = tournaments;
        this.clock = clock;
        this.log = log;
    }

    public void execute(int playerId) {
        Tournament tournament = tournaments.current();
        tournament.remove(playerId, clock.now());
        tournaments.save(tournament);
        ArbiterAction action = tournament.log().getLast();
        log.append(new TournamentLogEntry(tournament.id(), action.at(), "PlayerRemoved: %s".formatted(action.player().details().name())));
    }
}

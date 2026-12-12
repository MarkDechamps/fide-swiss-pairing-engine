package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Tournament;

public class RemovePlayer {
    private final TournamentPort tournaments;
    private final ClockPort clock;

    public RemovePlayer(TournamentPort tournaments, ClockPort clock) {
        this.tournaments = tournaments;
        this.clock = clock;
    }

    public void execute(int playerId) {
        Tournament tournament = tournaments.current();
        tournament.remove(playerId, clock.now());
        tournaments.save(tournament);
    }
}

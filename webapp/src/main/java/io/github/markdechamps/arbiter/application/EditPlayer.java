package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;

public class EditPlayer {
    private final TournamentPort tournaments;
    private final ClockPort clock;

    public EditPlayer(TournamentPort tournaments, ClockPort clock) {
        this.tournaments = tournaments;
        this.clock = clock;
    }

    public void execute(int playerId, PlayerDetails details) {
        Tournament tournament = tournaments.current();
        tournament.edit(playerId, details, clock.now());
        tournaments.save(tournament);
    }
}

package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;

public class RegisterPlayer {
    private final TournamentPort tournaments;
    private final ClockPort clock;

    public RegisterPlayer(TournamentPort tournaments, ClockPort clock) {
        this.tournaments = tournaments;
        this.clock = clock;
    }

    public void execute(PlayerDetails details) {
        Tournament tournament = tournaments.current();
        tournament.register(details, clock.now());
        tournaments.save(tournament);
    }
}

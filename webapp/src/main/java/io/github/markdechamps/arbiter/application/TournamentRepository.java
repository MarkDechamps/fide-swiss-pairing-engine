package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.util.Optional;

/** Scaffolding stub of the port: stores the library tournament, with its recorded rounds. */
public interface TournamentRepository {
    TournamentId add(Tournament tournament);

    Optional<Tournament> find(TournamentId id);
}

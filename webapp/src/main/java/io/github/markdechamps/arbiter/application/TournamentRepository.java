package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.List;

public interface TournamentRepository {
    void save(Tournament tournament);

    List<Tournament> findAllNewestFirst();
}

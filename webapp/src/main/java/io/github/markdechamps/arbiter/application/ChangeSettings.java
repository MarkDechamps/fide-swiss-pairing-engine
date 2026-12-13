package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.SettingsFrozenException;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.tournament.TournamentSettings;

/** Changes the Tournament Settings, which is possible only while the Tournament is Preparing. */
public class ChangeSettings {
    private final TournamentRepository repository;

    public ChangeSettings(TournamentRepository repository) {
        this.repository = repository;
    }

    public void execute(TournamentSettings settings) {
        TournamentLog log = repository.load();
        if (log.lifecycle() != Lifecycle.PREPARING) {
            throw new SettingsFrozenException("The settings cannot change once the tournament is running");
        }
        repository.save(log.withSettings(settings));
    }
}

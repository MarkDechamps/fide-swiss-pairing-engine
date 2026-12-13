package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.SettingsFrozenException;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.tournament.TournamentSettings;
import java.time.Clock;
import java.util.Optional;

/** Changes the Tournament Settings, which is possible only while the Tournament is Preparing. */
public class ChangeSettings {
    private final TournamentRepository repository;

    private final Clock clock;

    public ChangeSettings(TournamentRepository repository) {
        this(repository, Clock.systemUTC());
    }

    public ChangeSettings(TournamentRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void execute(TournamentSettings settings) {
        TournamentLog log = repository.load();
        if (log.lifecycle() != Lifecycle.PREPARING) {
            throw new SettingsFrozenException("The settings cannot change once the tournament is running");
        }
        repository.save(log.append(new LogEntry(
                clock.instant(), ActionType.SETTINGS_CHANGED, Optional.empty(), Optional.empty(), Optional.of(settings))));
    }
}

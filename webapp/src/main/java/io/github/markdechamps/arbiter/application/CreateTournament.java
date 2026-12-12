package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.ProfileId;
import io.github.markdechamps.arbiter.domain.Rounds;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentDates;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import io.github.markdechamps.arbiter.domain.TournamentName;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class CreateTournament {
    private final ProfileCatalogue catalogue;
    private final TournamentRepository repository;
    private final TournamentLog log;
    private final Clock clock;

    public CreateTournament(
            ProfileCatalogue catalogue, TournamentRepository repository, TournamentLog log, Clock clock) {
        this.catalogue = catalogue;
        this.repository = repository;
        this.log = log;
        this.clock = clock;
    }

    public CreateTournamentResult execute(CreateTournamentCommand command) {
        Map<String, String> errors = new LinkedHashMap<>();
        TournamentName name = null;
        try {
            name = new TournamentName(command.name());
        } catch (IllegalArgumentException e) {
            errors.put("name", "Enter a name");
        }
        LocalDate start = parseDate(command.startDate(), "startDate", "Enter a start date as yyyy-mm-dd", errors);
        LocalDate end = parseDate(command.endDate(), "endDate", "Enter an end date as yyyy-mm-dd", errors);
        TournamentDates dates = null;
        if (start != null && end != null) {
            try {
                dates = new TournamentDates(start, end);
            } catch (IllegalArgumentException e) {
                errors.put("endDate", "The end date must not be before the start date");
            }
        }
        ProfileId profile = knownProfile(command.profile());
        if (profile == null) {
            errors.put("profile", "Choose a profile");
        }
        Rounds rounds = parseRounds(command.rounds());
        if (rounds == null) {
            errors.put("rounds", "Enter a whole number of rounds, 1 or more");
        }
        if (!errors.isEmpty()) {
            return new CreateTournamentResult(null, errors);
        }
        Tournament tournament =
                new Tournament(new TournamentId(UUID.randomUUID()), name, dates, profile, rounds, Lifecycle.PREPARING);
        repository.save(tournament);
        log.append(new TournamentLogEntry(tournament.id(), clock.instant(), "Tournament created"));
        return new CreateTournamentResult(tournament, Map.of());
    }

    private static LocalDate parseDate(String value, String field, String message, Map<String, String> errors) {
        try {
            return LocalDate.parse(value == null ? "" : value.strip());
        } catch (DateTimeParseException e) {
            errors.put(field, message);
            return null;
        }
    }

    private ProfileId knownProfile(String value) {
        return catalogue.profiles().stream()
                .map(ProfileOption::id)
                .filter(id -> id.value().equals(value))
                .findFirst()
                .orElse(null);
    }

    private static Rounds parseRounds(String value) {
        try {
            return new Rounds(Integer.parseInt(value == null ? "" : value.strip()));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

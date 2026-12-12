package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.ProfileId;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class CreateTournamentTest {

    private static final Instant NOW = Instant.parse("2026-02-01T10:15:30Z");

    private final List<Tournament> stored = new ArrayList<>();
    private final List<TournamentLogEntry> logged = new ArrayList<>();
    private final ProfileCatalogue catalogue =
            () -> List.of(new ProfileOption(new ProfileId("double-fake"), "Fake System", "Fake Edition"));
    private final TournamentRepository repository = new TournamentRepository() {
        @Override
        public void save(Tournament tournament) {
            stored.add(tournament);
        }

        @Override
        public List<Tournament> findAllNewestFirst() {
            return stored.reversed();
        }
    };
    private final TournamentLog log = new TournamentLog() {
        @Override
        public void append(TournamentLogEntry entry) {
            logged.add(entry);
        }

        @Override
        public List<TournamentLogEntry> entries() {
            return logged;
        }
    };
    private final CreateTournament createTournament =
            new CreateTournament(catalogue, repository, log, Clock.fixed(NOW, ZoneOffset.UTC));

    private CreateTournamentResult create(String name, String start, String end, String profile, String rounds) {
        return createTournament.execute(new CreateTournamentCommand(name, start, end, profile, rounds));
    }

    private CreateTournamentResult createValid() {
        return create("Spring Open", "2026-03-01", "2026-03-03", "double-fake", "5");
    }

    @Test
    @Tag("AC-1")
    void AC_1_a_valid_command_stores_exactly_the_submitted_values() {
        CreateTournamentResult result = createValid();

        assertThat(result.errors()).isEmpty();
        assertThat(stored).hasSize(1);
        Tournament t = stored.get(0);
        assertThat(t.name().value()).isEqualTo("Spring Open");
        assertThat(t.dates().start()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(t.dates().end()).isEqualTo(LocalDate.of(2026, 3, 3));
        assertThat(t.profileId().value()).isEqualTo("double-fake");
        assertThat(t.rounds().value()).isEqualTo(5);
        assertThat(result.tournament()).isEqualTo(t);
    }

    @Test
    @Tag("AC-2a")
    void AC_2a_blank_or_whitespace_name_is_rejected_on_the_name_field() {
        for (String name : new String[] {"", "   ", null}) {
            CreateTournamentResult result = create(name, "2026-03-01", "2026-03-03", "double-fake", "5");

            assertThat(result.errors()).containsOnlyKeys("name");
            assertThat(result.errors().get("name")).isNotBlank();
        }
        assertThat(stored).isEmpty();
    }

    @Test
    @Tag("AC-2b")
    void AC_2b_end_before_start_is_rejected_on_the_end_date_field() {
        CreateTournamentResult result = create("Spring Open", "2026-03-03", "2026-03-02", "double-fake", "5");

        assertThat(result.errors()).containsOnlyKeys("endDate");
        assertThat(result.errors().get("endDate")).isNotBlank();
        assertThat(stored).isEmpty();
    }

    @Test
    @Tag("AC-2b")
    void AC_2b_end_equal_to_start_is_accepted() {
        CreateTournamentResult result = create("One Day", "2026-03-01", "2026-03-01", "double-fake", "5");

        assertThat(result.errors()).isEmpty();
        assertThat(stored).hasSize(1);
    }

    @Test
    @Tag("AC-2c")
    void AC_2c_rounds_zero_negative_or_non_numeric_are_rejected_on_the_rounds_field() {
        for (String rounds : new String[] {"0", "-3", "abc", "", "2.5"}) {
            CreateTournamentResult result = create("Spring Open", "2026-03-01", "2026-03-03", "double-fake", rounds);

            assertThat(result.errors()).as("rounds=" + rounds).containsOnlyKeys("rounds");
            assertThat(result.errors().get("rounds")).isNotBlank();
        }
        assertThat(stored).isEmpty();
    }

    @Test
    @Tag("AC-2d")
    void AC_2d_missing_or_unknown_profile_is_rejected_on_the_profile_field() {
        for (String profile : new String[] {null, "", "no-such-profile"}) {
            CreateTournamentResult result = create("Spring Open", "2026-03-01", "2026-03-03", profile, "5");

            assertThat(result.errors()).as("profile=" + profile).containsOnlyKeys("profile");
            assertThat(result.errors().get("profile")).isNotBlank();
        }
        assertThat(stored).isEmpty();
    }

    @Test
    @Tag("AC-2e")
    void AC_2e_several_invalid_fields_give_one_message_each() {
        CreateTournamentResult result = create(" ", "2026-03-03", "2026-03-01", "nope", "0");

        assertThat(result.errors()).containsOnlyKeys("name", "endDate", "profile", "rounds");
        assertThat(stored).isEmpty();
    }

    @Test
    @Tag("AC-3")
    void AC_3_the_stored_tournament_is_preparing() {
        createValid();

        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).lifecycle()).isEqualTo(Lifecycle.PREPARING);
    }

    @Test
    @Tag("AC-4")
    void AC_4_success_appends_one_log_entry_with_the_clock_instant() {
        createValid();

        assertThat(logged).hasSize(1);
        assertThat(logged.get(0).at()).isEqualTo(NOW);
        assertThat(logged.get(0).description().toLowerCase()).contains("created");
        assertThat(logged.get(0).tournamentId()).isEqualTo(stored.get(0).id());
    }

    @Test
    @Tag("AC-4")
    void AC_4_rejected_creation_appends_no_log_entry() {
        CreateTournamentResult result = create("", "2026-03-01", "2026-03-03", "double-fake", "5");

        assertThat(result.errors()).containsOnlyKeys("name");
        assertThat(logged).isEmpty();
    }

    @Test
    @Tag("AC-7")
    void AC_7_profile_ids_come_from_the_catalogue_port() {
        assertThat(create("A", "2026-03-01", "2026-03-03", "double-fake", "5").errors())
                .isEmpty();
        assertThat(create("B", "2026-03-01", "2026-03-03", "dutch", "5").errors())
                .containsOnlyKeys("profile");
    }
}

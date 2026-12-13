package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.InvalidPlayerException;
import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;
import io.github.markdechamps.arbiter.domain.TournamentLogEntry;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** AC-8 and AC-10 of the register-players ticket, through the use cases and the Tournament Log port. */
class PlayerLogPortTest {
    private static final Instant NOW = Instant.parse("2026-03-04T05:06:07Z");

    private static final class FakePort implements TournamentPort {
        Tournament tournament = Tournament.preparing();

        @Override
        public Tournament current() {
            return tournament;
        }

        @Override
        public void save(Tournament t) {
            tournament = t;
        }
    }

    private static final class RecordingLog implements TournamentLog {
        final List<TournamentLogEntry> recorded = new ArrayList<>();

        @Override
        public void append(TournamentLogEntry entry) {
            recorded.add(entry);
        }

        @Override
        public List<TournamentLogEntry> entries() {
            return List.copyOf(recorded);
        }
    }

    private final FakePort port = new FakePort();
    private final RecordingLog log = new RecordingLog();
    private final ClockPort clock = () -> NOW;
    private final RegisterPlayer register = new RegisterPlayer(port, clock, log);
    private final EditPlayer edit = new EditPlayer(port, clock, log);
    private final RemovePlayer remove = new RemovePlayer(port, clock, log);

    private static PlayerDetails details(String name, String fideId, String rating) {
        return new PlayerDetails(name, fideId, rating, "", "", "", "", "");
    }

    private int idOf(String name) {
        return port.current().players().stream()
                .filter(p -> p.details().name().equals(name))
                .findFirst()
                .orElseThrow()
                .id();
    }

    @Test
    @Tag("AC-10")
    void AC_10_each_successful_register_edit_and_remove_appends_one_entry_naming_the_player() {
        register.execute(details("Ann", "", ""));
        assertThat(log.recorded).hasSize(1);
        assertThat(log.recorded.get(0).description()).contains("Registered").contains("Ann");

        edit.execute(idOf("Ann"), details("Anna", "", ""));
        assertThat(log.recorded).hasSize(2);
        assertThat(log.recorded.get(1).description()).contains("Edited").contains("Anna");

        remove.execute(idOf("Anna"));
        assertThat(log.recorded).hasSize(3);
        assertThat(log.recorded.get(2).description()).contains("Removed").contains("Anna");
    }

    @Test
    @Tag("AC-10")
    void AC_10_a_refused_change_appends_no_entry() {
        register.execute(details("Ann", "111", ""));
        int ann = idOf("Ann");

        assertThatThrownBy(() -> register.execute(details("", "", ""))).isInstanceOf(InvalidPlayerException.class);
        assertThatThrownBy(() -> register.execute(details("Bob", "111", ""))).isInstanceOf(InvalidPlayerException.class);
        assertThatThrownBy(() -> edit.execute(ann, details("Ann", "12A45", ""))).isInstanceOf(InvalidPlayerException.class);

        assertThat(log.recorded).hasSize(1);
    }

    @Test
    @Tag("AC-8")
    void AC_8_players_are_ordered_by_rating_descending_then_name_with_unrated_last_by_name() {
        register.execute(details("Zed", "", "1500"));
        register.execute(details("Yan", "", ""));
        register.execute(details("Top", "", "2100"));
        register.execute(details("Amy", "", "1500"));
        register.execute(details("Bea", "", ""));
        register.execute(details("Low", "", "0"));

        List<String> names =
                port.current().players().stream().map(p -> p.details().name()).toList();

        assertThat(names).containsExactly("Top", "Amy", "Zed", "Low", "Bea", "Yan");
    }
}

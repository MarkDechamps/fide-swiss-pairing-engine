package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerEdited;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRegistered;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRemoved;
import io.github.markdechamps.arbiter.domain.InvalidPlayerException;
import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** AC-6, AC-8 and AC-10 of the register-players ticket, through the use cases. */
class PlayerRulesTest {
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

    private final FakePort port = new FakePort();
    private final ClockPort clock = () -> NOW;
    private final RegisterPlayer register = new RegisterPlayer(port, clock);
    private final EditPlayer edit = new EditPlayer(port, clock);
    private final RemovePlayer remove = new RemovePlayer(port, clock);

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
    @Tag("AC-6")
    void AC_6_a_duplicate_fide_id_is_refused_on_add_with_the_message_on_fideId() {
        register.execute(details("A", "111", ""));

        assertThatThrownBy(() -> register.execute(details("B", "111", "")))
                .isInstanceOfSatisfying(InvalidPlayerException.class, e -> assertThat(e.errors())
                        .containsEntry("fideId", "Another player has this FIDE id"));
        assertThat(port.current().players()).hasSize(1);
    }

    @Test
    @Tag("AC-6")
    void AC_6_a_duplicate_fide_id_is_refused_on_edit_but_the_own_id_is_accepted() {
        register.execute(details("A", "111", ""));
        register.execute(details("B", "222", ""));
        int b = idOf("B");

        assertThatThrownBy(() -> edit.execute(b, details("B", "111", "")))
                .isInstanceOfSatisfying(InvalidPlayerException.class, e -> assertThat(e.errors())
                        .containsEntry("fideId", "Another player has this FIDE id"));

        edit.execute(b, details("B2", "222", ""));
        assertThat(idOf("B2")).isEqualTo(b);
    }

    @Test
    @Tag("AC-4")
    void AC_4_players_are_listed_by_rating_descending_then_name_with_unrated_last() {
        register.execute(details("Zed", "", "1500"));
        register.execute(details("Nobody", "", ""));
        register.execute(details("Top", "", "2100"));
        register.execute(details("Amy", "", "1500"));

        List<String> names =
                port.current().players().stream().map(p -> p.details().name()).toList();

        assertThat(names).containsExactly("Top", "Amy", "Zed", "Nobody");
    }

    @Test
    @Tag("AC-10")
    void AC_10_each_success_appends_exactly_one_entry_with_timestamp_and_player() {
        register.execute(details("A", "", ""));
        assertThat(port.current().log()).hasSize(1);
        assertThat(port.current().log().get(0)).isInstanceOf(PlayerRegistered.class);
        assertThat(port.current().log().get(0).at()).isEqualTo(NOW);
        assertThat(port.current().log().get(0).player().details().name()).isEqualTo("A");

        edit.execute(idOf("A"), details("A2", "", ""));
        assertThat(port.current().log()).hasSize(2);
        assertThat(port.current().log().get(1)).isInstanceOf(PlayerEdited.class);
        assertThat(port.current().log().get(1).at()).isEqualTo(NOW);

        remove.execute(idOf("A2"));
        assertThat(port.current().log()).hasSize(3);
        assertThat(port.current().log().get(2)).isInstanceOf(PlayerRemoved.class);
        assertThat(port.current().log().get(2).at()).isEqualTo(NOW);
    }

    @Test
    @Tag("AC-10")
    void AC_10_a_refused_change_appends_nothing() {
        register.execute(details("A", "111", ""));
        int a = idOf("A");

        assertThatThrownBy(() -> register.execute(details("", "", ""))).isInstanceOf(InvalidPlayerException.class);
        assertThatThrownBy(() -> register.execute(details("B", "111", ""))).isInstanceOf(InvalidPlayerException.class);
        assertThatThrownBy(() -> edit.execute(a, details("A", "x", ""))).isInstanceOf(InvalidPlayerException.class);

        assertThat(port.current().log()).hasSize(1);
    }
}

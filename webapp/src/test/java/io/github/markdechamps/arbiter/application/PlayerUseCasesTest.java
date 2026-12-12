package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerEdited;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRegistered;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRemoved;
import io.github.markdechamps.arbiter.domain.DomainException;
import io.github.markdechamps.arbiter.domain.Player;
import io.github.markdechamps.arbiter.domain.PlayerDetails;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.time.Instant;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class PlayerUseCasesTest {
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

    private static PlayerDetails named(String name) {
        return new PlayerDetails(name, "", "", "", "", "", "", "");
    }

    @Test
    @Tag("AC-1")
    @Tag("AC-5")
    void AC_5_register_appends_one_entry_stamped_with_the_clock_port_time() {
        register.execute(named("A"));

        Player a = playerAt(port.current(), 0);
        assertThat(port.current().log()).containsExactly(new PlayerRegistered(NOW, a));
    }

    @Test
    @Tag("AC-2")
    @Tag("AC-5")
    void AC_5_edit_and_remove_each_append_one_entry_stamped_with_the_clock_port_time() {
        register.execute(named("A"));
        int id = playerAt(port.current(), 0).id();

        edit.execute(id, named("A2"));
        Player edited = playerAt(port.current(), 0);
        remove.execute(id);

        assertThat(port.current().log()).hasSize(3);
        assertThat(port.current().log().get(1)).isEqualTo(new PlayerEdited(NOW, edited));
        assertThat(port.current().log().get(2)).isEqualTo(new PlayerRemoved(NOW, edited));
        assertThat(port.current().players()).isEmpty();
    }

    @Test
    @Tag("AC-5")
    void AC_5_a_refused_action_appends_nothing() {
        assertThatThrownBy(() -> register.execute(named(""))).isInstanceOf(DomainException.class);

        assertThat(port.current().log()).isEmpty();
    }

    private static Player playerAt(Tournament t, int index) {
        assertThat(t.players()).hasSizeGreaterThan(index);
        return t.players().get(index);
    }
}

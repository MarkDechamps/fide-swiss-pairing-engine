package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** AC-11 of the register-players ticket. */
class TournamentRunningPlayersTest {
    private static final Instant AT = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    @Tag("AC-11")
    void AC_11_a_running_tournament_refuses_add_edit_and_remove_and_keeps_players_and_log() {
        Tournament preparing = Tournament.preparing();
        preparing.register(new PlayerDetails("A", "", "", "", "", "", "", ""), AT);
        Tournament t = Tournament.inLifecycle(Lifecycle.RUNNING, preparing.log());
        List<Player> playersBefore = List.copyOf(t.players());
        List<ArbiterAction> logBefore = List.copyOf(t.log());
        int id = playersBefore.get(0).id();
        PlayerDetails other = new PlayerDetails("B", "", "", "", "", "", "", "");

        assertThatThrownBy(() -> t.register(other, AT)).isInstanceOf(TournamentNotPreparingException.class);
        assertThatThrownBy(() -> t.edit(id, other, AT)).isInstanceOf(TournamentNotPreparingException.class);
        assertThatThrownBy(() -> t.remove(id, AT)).isInstanceOf(TournamentNotPreparingException.class);

        assertThat(t.players()).isEqualTo(playersBefore);
        assertThat(t.log()).isEqualTo(logBefore);
    }
}

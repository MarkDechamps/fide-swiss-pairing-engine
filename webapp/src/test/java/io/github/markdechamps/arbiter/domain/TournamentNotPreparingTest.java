package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TournamentNotPreparingTest {
    private static final Instant AT = Instant.parse("2026-01-01T10:00:00Z");

    @ParameterizedTest
    @Tag("AC-11")
    @EnumSource(
            value = Lifecycle.class,
            names = {"RUNNING", "FINISHED"})
    void AC_11_register_edit_and_remove_throw_and_leave_the_log_unchanged(Lifecycle lifecycle) {
        Tournament preparing = Tournament.preparing();
        preparing.register(new PlayerDetails("A", "", "", "", "", "", "", ""), AT);
        Tournament t = Tournament.inLifecycle(lifecycle, preparing.log());
        List<ArbiterAction> before = t.log();
        int id = t.players().get(0).id();
        PlayerDetails other = new PlayerDetails("B", "", "", "", "", "", "", "");

        assertThatThrownBy(() -> t.register(other, AT)).isInstanceOf(TournamentNotPreparingException.class);
        assertThatThrownBy(() -> t.edit(id, other, AT)).isInstanceOf(TournamentNotPreparingException.class);
        assertThatThrownBy(() -> t.remove(id, AT)).isInstanceOf(TournamentNotPreparingException.class);

        assertThat(t.log()).isEqualTo(before);
    }
}

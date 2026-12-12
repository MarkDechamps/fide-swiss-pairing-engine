package io.github.markdechamps.arbiter.adapter.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.Tournament;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class InMemoryTournamentAdapterTest {
    @Test
    @Tag("AC-1")
    void AC_1_the_current_tournament_starts_out_preparing() {
        Tournament current = new InMemoryTournamentAdapter().current();

        assertThat(current).isNotNull();
        assertThat(current.lifecycle()).isEqualTo(Lifecycle.PREPARING);
    }

    @Test
    @Tag("AC-5")
    void AC_5_a_saved_tournament_is_the_current_one() {
        InMemoryTournamentAdapter adapter = new InMemoryTournamentAdapter();
        Tournament running = Tournament.inLifecycle(Lifecycle.RUNNING);

        adapter.save(running);

        assertThat(adapter.current()).isSameAs(running);
    }
}

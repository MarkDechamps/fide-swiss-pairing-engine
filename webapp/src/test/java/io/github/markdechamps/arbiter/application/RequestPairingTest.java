package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.PairingRefusedException;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.arbiter.support.Fixtures;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class RequestPairingTest {

    @Test
    @Tag("AC-1")
    void AC_1_proposal_equals_the_library_pairing_entry_for_entry() {
        Scenario s = new Scenario(7);
        ProposedPairing expected = ProposedPairing.of(Fixtures.tournamentOf(7).pairNextRound());

        s.request.execute();

        assertThat(s.log().roundState()).contains(RoundState.PROPOSED);
        assertThat(s.log().currentPairing()).contains(expected);
        assertThat(s.proposal().boards()).hasSize(3);
        assertThat(s.proposal().pairingAllocatedBye()).isEqualTo(expected.pairingAllocatedBye());
    }

    @Test
    @Tag("AC-1")
    void AC_1_replaying_the_stored_log_shows_the_same_proposal_without_calling_the_engine_again() {
        Scenario s = new Scenario(7);
        s.request.execute();
        ProposedPairing proposed = s.proposal();
        List<LogEntry> stored = s.log().entries();

        TournamentLog replayed = Fixtures.preparingLog(7);
        for (LogEntry entry : stored) {
            replayed = replayed.append(entry);
        }

        assertThat(replayed.currentPairing()).contains(proposed);
        assertThat(replayed.roundState()).contains(RoundState.PROPOSED);
        assertThat(s.engine.calls()).isEqualTo(1);
    }

    @Test
    @Tag("AC-5")
    void AC_5_a_pairing_the_library_refuses_gives_a_readable_error_and_changes_nothing() {
        Scenario s = new Scenario(3);
        var request = new RequestPairing(s.repository, Fixtures.refusingEngine("At least two players are needed"), s.clock);

        assertThatThrownBy(request::execute)
                .isInstanceOf(PairingRefusedException.class)
                .hasMessageContaining("At least two players are needed");

        assertThat(s.log().roundState()).isEmpty();
        assertThat(s.log().currentPairing()).isEmpty();
        assertThat(s.log().entries()).isEmpty();
        assertThat(s.log().lifecycle()).isEqualTo(Lifecycle.PREPARING);
    }

    @Test
    @Tag("AC-6")
    void AC_6_requesting_appends_exactly_one_timestamped_entry() {
        Scenario s = new Scenario(7);

        s.request.execute();

        assertThat(s.log().entries()).hasSize(1);
        assertThat(s.log().entries().get(0).type()).isEqualTo(ActionType.PAIRING_REQUESTED);
        assertThat(s.log().entries().get(0).at()).isEqualTo(Fixtures.START);
    }
}

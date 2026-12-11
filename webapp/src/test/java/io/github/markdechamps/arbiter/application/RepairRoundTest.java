package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.domain.RoundHasResultsException;
import io.github.markdechamps.arbiter.domain.RoundState;
import io.github.markdechamps.arbiter.support.Fixtures;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class RepairRoundTest {

    @Test
    @Tag("AC-4")
    void AC_4_repairing_calls_the_engine_again_and_the_new_proposal_replaces_the_old() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.adjust(new Adjustment.SwapColours(1));
        s.publish.execute();
        s.unpublish.execute();
        ProposedPairing adjusted = s.proposal();
        ProposedPairing fresh = ProposedPairing.of(Fixtures.tournamentOf(7).pairNextRound());

        s.repair.execute();

        assertThat(s.engine.calls()).isEqualTo(2);
        assertThat(s.log().currentPairing()).contains(fresh);
        assertThat(fresh).isNotEqualTo(adjusted);
        assertThat(s.log().roundState()).contains(RoundState.PROPOSED);
        assertThat(s.log().lifecycle()).isEqualTo(Lifecycle.RUNNING);
        assertThat(s.log().entries().get(s.log().entries().size() - 1).type()).isEqualTo(ActionType.ROUND_REPAIRED);

        s.publish.execute();
        assertThat(s.log().roundState()).contains(RoundState.PUBLISHED);
    }

    @Test
    @Tag("AC-4")
    void AC_4_repairing_with_a_result_is_refused_and_changes_nothing() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.publish.execute();
        s.repository.save(s.log().append(new LogEntry(
                Fixtures.START.plusSeconds(3600), ActionType.RESULT_ENTERED, Optional.empty(), Optional.empty())));
        int entries = s.log().entries().size();

        assertThatThrownBy(s.repair::execute)
                .isInstanceOf(RoundHasResultsException.class)
                .hasMessageContaining("result");

        assertThat(s.engine.calls()).isEqualTo(1);
        assertThat(s.log().entries()).hasSize(entries);
    }
}

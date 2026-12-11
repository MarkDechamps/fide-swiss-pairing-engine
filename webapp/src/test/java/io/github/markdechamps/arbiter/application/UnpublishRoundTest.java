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
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class UnpublishRoundTest {

    private Scenario published() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.publish.execute();
        return s;
    }

    private void enterResult(Scenario s) {
        s.repository.save(s.log().append(new LogEntry(
                Fixtures.START.plusSeconds(3600), ActionType.RESULT_ENTERED, Optional.empty(), Optional.empty())));
    }

    @Test
    @Tag("AC-4")
    void AC_4_unpublishing_without_results_returns_a_proposed_round_in_a_running_tournament() {
        Scenario s = published();

        s.unpublish.execute();

        assertThat(s.log().roundState()).contains(RoundState.PROPOSED);
        assertThat(s.log().lifecycle()).isEqualTo(Lifecycle.RUNNING);
        assertThat(s.log().entries().get(2).type()).isEqualTo(ActionType.ROUND_UNPUBLISHED);
    }

    @Test
    @Tag("AC-4")
    void AC_4_the_unpublished_round_can_be_adjusted_and_published_again() {
        Scenario s = published();
        s.unpublish.execute();
        var before = s.proposal();

        AdjustmentResult result = s.adjust(new Adjustment.SwapColours(1));
        s.publish.execute();

        assertThat(result.applied()).isTrue();
        assertThat(s.proposal()).isNotEqualTo(before);
        assertThat(s.log().roundState()).contains(RoundState.PUBLISHED);
    }

    @Test
    @Tag("AC-4")
    void AC_4_unpublishing_with_a_result_is_refused_with_a_clear_message_and_changes_nothing() {
        Scenario s = published();
        enterResult(s);
        int entries = s.log().entries().size();

        assertThatThrownBy(s.unpublish::execute)
                .isInstanceOf(RoundHasResultsException.class)
                .hasMessageContaining("result");

        assertThat(s.log().roundState()).contains(RoundState.PUBLISHED);
        assertThat(s.log().entries()).hasSize(entries);
    }
}

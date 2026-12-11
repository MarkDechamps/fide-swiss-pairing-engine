package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.RoundState;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class PublishRoundTest {

    @Test
    @Tag("AC-3")
    void AC_3_publishing_makes_a_published_round_and_the_tournament_running() {
        Scenario s = new Scenario(7);
        s.request.execute();
        assertThat(s.log().lifecycle()).isEqualTo(Lifecycle.PREPARING);

        s.publish.execute();

        assertThat(s.log().roundState()).contains(RoundState.PUBLISHED);
        assertThat(s.log().lifecycle()).isEqualTo(Lifecycle.RUNNING);
        assertThat(s.log().entries().get(1).type()).isEqualTo(ActionType.ROUND_PUBLISHED);
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_published_round_can_no_longer_be_adjusted() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.publish.execute();
        var published = s.log().currentPairing();

        assertThatThrownBy(() -> s.adjust(new Adjustment.SwapColours(1))).isInstanceOf(IllegalStateException.class);

        assertThat(s.log().currentPairing()).isEqualTo(published);
        assertThat(s.log().entries()).hasSize(2);
    }

    @Test
    @Tag("AC-3")
    void AC_3_a_proposed_round_alone_does_not_start_the_tournament() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.adjust(new Adjustment.SwapColours(1));

        assertThat(s.log().roundState()).contains(RoundState.PROPOSED);
        assertThat(s.log().lifecycle()).isEqualTo(Lifecycle.PREPARING);
    }
}

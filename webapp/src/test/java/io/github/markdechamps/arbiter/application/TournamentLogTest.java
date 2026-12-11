package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.Acknowledgement;
import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.domain.LogEntry;
import io.github.markdechamps.arbiter.support.Fixtures;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TournamentLogTest {

    @Test
    @Tag("AC-6")
    void AC_6_each_successful_action_appends_exactly_one_entry_in_order_with_its_type_and_moment() {
        Scenario s = new Scenario(7);
        var byeHolder = Fixtures.tournamentOf(7).pairNextRound().boards().get(2).white();

        s.request.execute();
        s.adjust(new Adjustment.SwapOpponents(1, 2));
        s.adjust(new Adjustment.SwapColours(1));
        s.adjust(new Adjustment.ChangeBye(byeHolder));
        s.checker.answering(Fixtures.illegal());
        s.adjust.execute(new Adjustment.SwapColours(2), new Acknowledgement(true, "Club rule"));
        s.publish.execute();
        s.unpublish.execute();
        s.repair.execute();
        s.publish.execute();

        List<LogEntry> entries = s.log().entries();
        assertThat(entries).extracting(LogEntry::type).containsExactly(
                ActionType.PAIRING_REQUESTED,
                ActionType.OPPONENTS_SWAPPED,
                ActionType.COLOURS_SWAPPED,
                ActionType.BYE_CHANGED,
                ActionType.OVERRIDE,
                ActionType.ROUND_PUBLISHED,
                ActionType.ROUND_UNPUBLISHED,
                ActionType.ROUND_REPAIRED,
                ActionType.ROUND_PUBLISHED);
        for (int i = 1; i < entries.size(); i++) {
            assertThat(entries.get(i).at()).isAfter(entries.get(i - 1).at());
        }
    }

    @Test
    @Tag("AC-6")
    void AC_6_refused_or_failed_actions_append_nothing() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.checker.answering(Fixtures.illegal());
        int before = s.log().entries().size();

        s.adjust(new Adjustment.SwapColours(1));
        s.adjust.execute(new Adjustment.SwapColours(1), new Acknowledgement(true, " "));
        assertThatThrownBy(s.unpublish::execute).isInstanceOf(RuntimeException.class);
        s.publish.execute();
        int published = s.log().entries().size();
        assertThatThrownBy(() -> s.adjust(new Adjustment.SwapColours(1))).isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> s.settings.execute(s.log().settings().with(io.github.markdechamps.fideswiss.tournament.SwissRulesEdition.PRE_2026))).isInstanceOf(RuntimeException.class);
        s.repository.save(s.log().append(new LogEntry(
                Fixtures.START.plusSeconds(3600), ActionType.RESULT_ENTERED, Optional.empty(), Optional.empty())));
        assertThatThrownBy(s.unpublish::execute).isInstanceOf(RuntimeException.class);
        assertThatThrownBy(s.repair::execute).isInstanceOf(RuntimeException.class);

        assertThat(before).isEqualTo(1);
        assertThat(published).isEqualTo(2);
        assertThat(s.log().entries()).hasSize(3);
    }
}

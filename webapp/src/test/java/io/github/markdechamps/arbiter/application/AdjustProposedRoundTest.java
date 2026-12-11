package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.domain.Acknowledgement;
import io.github.markdechamps.arbiter.domain.ActionType;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.support.Fixtures;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing.ProposedBoard;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class AdjustProposedRoundTest {
    private Scenario s;
    private ProposedPairing original;

    @BeforeEach
    void pairedField() {
        s = new Scenario(7);
        s.request.execute();
        original = s.proposal();
    }

    private ProposedBoard board(int number) {
        return original.boards().get(number - 1);
    }

    private ProposedPairing current() {
        return s.proposal();
    }

    @Test
    @Tag("AC-2")
    void AC_2_swapping_opponents_of_two_boards_is_checked_and_applied_when_legal() {
        s.checker.answering(Fixtures.legal());

        AdjustmentResult result = s.adjust(new Adjustment.SwapOpponents(1, 2));

        ProposedPairing expected = ProposedPairing.of(
                List.of(
                        new ProposedBoard(board(1).white(), board(2).black()),
                        new ProposedBoard(board(2).white(), board(1).black()),
                        board(3)),
                original.pairingAllocatedBye());
        assertThat(result.applied()).isTrue();
        assertThat(result.check().isLegal()).isTrue();
        assertThat(s.checker.asked()).containsExactly(expected);
        assertThat(current()).isEqualTo(expected);
        assertThat(s.log().entries()).extracting("type")
                .containsExactly(ActionType.PAIRING_REQUESTED, ActionType.OPPONENTS_SWAPPED);
    }

    @Test
    @Tag("AC-2")
    void AC_2_swapping_colours_on_a_board_is_applied_when_legal() {
        AdjustmentResult result = s.adjust(new Adjustment.SwapColours(2));

        assertThat(result.applied()).isTrue();
        assertThat(current().boards())
                .containsExactly(board(1), new ProposedBoard(board(2).black(), board(2).white()), board(3));
        assertThat(s.log().entries()).extracting("type")
                .containsExactly(ActionType.PAIRING_REQUESTED, ActionType.COLOURS_SWAPPED);
    }

    @Test
    @Tag("AC-2")
    void AC_2_changing_the_bye_gives_the_old_holder_the_seat_of_the_new_one() {
        ParticipantId oldBye = original.pairingAllocatedBye().orElseThrow();
        ParticipantId newBye = board(3).white();

        AdjustmentResult result = s.adjust(new Adjustment.ChangeBye(newBye));

        assertThat(result.applied()).isTrue();
        assertThat(current().pairingAllocatedBye()).contains(newBye);
        assertThat(current().boards().get(2)).isEqualTo(new ProposedBoard(oldBye, board(3).black()));
        assertThat(s.log().entries()).extracting("type")
                .containsExactly(ActionType.PAIRING_REQUESTED, ActionType.BYE_CHANGED);
    }

    @Test
    @Tag("AC-2")
    void AC_2_an_illegal_change_without_acknowledgement_is_rejected_and_shows_the_violations() {
        s.checker.answering(Fixtures.illegal());

        AdjustmentResult result = s.adjust(new Adjustment.SwapColours(1));

        assertThat(result.applied()).isFalse();
        assertThat(result.check().isLegal()).isFalse();
        assertThat(result.check().violations()).isEqualTo(Fixtures.illegal().violations());
        assertThat(current()).isEqualTo(original);
        assertThat(s.log().entries()).hasSize(1);
    }

    @Test
    @Tag("AC-2")
    void AC_2_an_acknowledgement_with_a_blank_reason_is_rejected() {
        s.checker.answering(Fixtures.illegal());

        AdjustmentResult blank = s.adjust.execute(new Adjustment.SwapColours(1), new Acknowledgement(true, "   "));
        AdjustmentResult empty = s.adjust.execute(new Adjustment.SwapColours(1), new Acknowledgement(true, ""));

        assertThat(blank.applied()).isFalse();
        assertThat(empty.applied()).isFalse();
        assertThat(blank.check().isLegal()).isFalse();
        assertThat(current()).isEqualTo(original);
        assertThat(s.log().entries()).hasSize(1);
    }

    @Test
    @Tag("AC-2")
    void AC_2_a_reason_without_acknowledgement_does_not_override() {
        s.checker.answering(Fixtures.illegal());

        AdjustmentResult result = s.adjust.execute(new Adjustment.SwapColours(1), new Acknowledgement(false, "because"));

        assertThat(result.applied()).isFalse();
        assertThat(current()).isEqualTo(original);
        assertThat(s.log().entries()).hasSize(1);
    }

    @Test
    @Tag("AC-2")
    void AC_2_an_illegal_change_with_acknowledgement_and_reason_is_applied_and_logged_as_override() {
        s.checker.answering(Fixtures.illegal());

        AdjustmentResult result =
                s.adjust.execute(new Adjustment.SwapColours(1), new Acknowledgement(true, "Players asked for it"));

        assertThat(result.applied()).isTrue();
        assertThat(result.check().isLegal()).isFalse();
        assertThat(current().boards().get(0)).isEqualTo(new ProposedBoard(board(1).black(), board(1).white()));
        assertThat(s.log().entries()).hasSize(2);
        var override = s.log().entries().get(1);
        assertThat(override.type()).isEqualTo(ActionType.OVERRIDE);
        assertThat(override.reason()).contains("Players asked for it");
        assertThat(override.pairing()).contains(current());
        assertThat(override.at()).isAfter(s.log().entries().get(0).at());
    }

    @Test
    @Tag("AC-2")
    void AC_2_an_acknowledgement_on_a_legal_change_applies_it_normally_without_an_override() {
        s.checker.answering(Fixtures.legal());

        AdjustmentResult result =
                s.adjust.execute(new Adjustment.SwapColours(1), new Acknowledgement(true, "not needed"));

        assertThat(result.applied()).isTrue();
        assertThat(s.log().entries()).extracting("type")
                .containsExactly(ActionType.PAIRING_REQUESTED, ActionType.COLOURS_SWAPPED);
        assertThat(Optional.of(current())).isNotEqualTo(Optional.of(original));
    }
}

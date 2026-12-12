package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class RoundsTest {

    @Test
    @Tag("AC-1")
    @DisplayName("AC-1: keepsTheValueOfOneRound")
    void keepsTheValueOfOneRound() {
        assertThat(new Rounds(1).value()).isEqualTo(1);
    }

    @Test
    @Tag("AC-1")
    @DisplayName("AC-1: rejectsZeroRounds")
    void rejectsZeroRounds() {
        assertThatThrownBy(() -> new Rounds(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-1")
    @DisplayName("AC-1: rejectsNegativeRounds")
    void rejectsNegativeRounds() {
        assertThatThrownBy(() -> new Rounds(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}

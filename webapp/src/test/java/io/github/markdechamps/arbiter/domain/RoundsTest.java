package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("AC-1")
class RoundsTest {

    @Test
    void one_round_is_accepted_and_retains_its_value() {
        assertThat(new Rounds(1).value()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void fewer_than_one_round_is_rejected(int value) {
        assertThatThrownBy(() -> new Rounds(value)).isInstanceOf(IllegalArgumentException.class);
    }
}

package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("AC-2")
class TournamentNameTest {

    @Test
    void surrounding_whitespace_is_stripped_from_the_name() {
        assertThat(new TournamentName("  Open  ").value()).isEqualTo("Open");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void a_missing_or_blank_name_is_rejected(String value) {
        assertThatThrownBy(() -> new TournamentName(value)).isInstanceOf(IllegalArgumentException.class);
    }
}

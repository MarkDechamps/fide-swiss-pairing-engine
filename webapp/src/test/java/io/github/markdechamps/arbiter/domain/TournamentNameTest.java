package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TournamentNameTest {

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: stripsSurroundingSpaces")
    void AC_2_stripsSurroundingSpaces() {
        assertThat(new TournamentName("  Open  ").value()).isEqualTo("Open");
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: rejectsNullName")
    void AC_2_rejectsNullName() {
        assertThatThrownBy(() -> new TournamentName(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: rejectsEmptyName")
    void AC_2_rejectsEmptyName() {
        assertThatThrownBy(() -> new TournamentName("")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: rejectsBlankName")
    void AC_2_rejectsBlankName() {
        assertThatThrownBy(() -> new TournamentName("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}

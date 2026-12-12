package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TournamentNameTest {

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: stripsSurroundingSpaces")
    void stripsSurroundingSpaces() {
        assertThat(new TournamentName("  Open  ").value()).isEqualTo("Open");
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: rejectsNullName")
    void rejectsNullName() {
        assertThatThrownBy(() -> new TournamentName(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: rejectsEmptyName")
    void rejectsEmptyName() {
        assertThatThrownBy(() -> new TournamentName("")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-2")
    @DisplayName("AC-2: rejectsBlankName")
    void rejectsBlankName() {
        assertThatThrownBy(() -> new TournamentName("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}

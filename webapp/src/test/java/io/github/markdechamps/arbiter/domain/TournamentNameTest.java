package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TournamentNameTest {

    @Test
    @Tag("AC-2")
    void stripsSurroundingSpaces() {
        assertThat(new TournamentName("  Open  ").value()).isEqualTo("Open");
    }

    @Test
    @Tag("AC-2")
    void rejectsNullName() {
        assertThatThrownBy(() -> new TournamentName(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-2")
    void rejectsEmptyName() {
        assertThatThrownBy(() -> new TournamentName("")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("AC-2")
    void rejectsBlankName() {
        assertThatThrownBy(() -> new TournamentName("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}

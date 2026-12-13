package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class TournamentDatesTest {

    private static final LocalDate DAY = LocalDate.of(2026, 3, 10);

    @Test
    @Tag("AC-3")
    @DisplayName("AC-3: allowsEndEqualToStart")
    void AC_3_allowsEndEqualToStart() {
        TournamentDates dates = new TournamentDates(DAY, DAY);
        assertThat(dates.start()).isEqualTo(DAY);
        assertThat(dates.end()).isEqualTo(DAY);
    }

    @Test
    @Tag("AC-3")
    @DisplayName("AC-3: allowsEndAfterStartAndKeepsBothDates")
    void AC_3_allowsEndAfterStartAndKeepsBothDates() {
        LocalDate end = DAY.plusDays(2);
        TournamentDates dates = new TournamentDates(DAY, end);
        assertThat(dates.start()).isEqualTo(DAY);
        assertThat(dates.end()).isEqualTo(end);
    }

    @Test
    @Tag("AC-3")
    @DisplayName("AC-3: rejectsEndBeforeStart")
    void AC_3_rejectsEndBeforeStart() {
        assertThatThrownBy(() -> new TournamentDates(DAY, DAY.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

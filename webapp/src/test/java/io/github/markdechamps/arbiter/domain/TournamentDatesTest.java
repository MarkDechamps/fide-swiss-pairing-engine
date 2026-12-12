package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("AC-3")
class TournamentDatesTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 1);

    @Test
    void a_tournament_can_start_and_end_on_the_same_day() {
        TournamentDates dates = new TournamentDates(START, START);

        assertThat(dates.start()).isEqualTo(START);
        assertThat(dates.end()).isEqualTo(START);
    }

    @Test
    void a_tournament_can_end_after_its_start_date() {
        LocalDate end = START.plusDays(1);
        TournamentDates dates = new TournamentDates(START, end);

        assertThat(dates.start()).isEqualTo(START);
        assertThat(dates.end()).isEqualTo(end);
    }

    @Test
    void an_end_date_before_the_start_date_is_rejected() {
        assertThatThrownBy(() -> new TournamentDates(START, START.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

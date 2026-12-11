package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.fideswiss.tournament.GameOutcome;
import io.github.markdechamps.fideswiss.tournament.Outcome;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ResultCodeTest {

    @ParameterizedTest(name = "{0} is {1}")
    @Tag("AC-2")
    @CsvSource({
        "1,WHITE_WINS",
        "d,DRAW",
        "=,DRAW",
        "0,BLACK_WINS",
        "f1,WHITE_WINS_BY_FORFEIT",
        "f2,BLACK_WINS_BY_FORFEIT",
        "f0,DOUBLE_FORFEIT",
        "h1,WHITE_HALF_BLACK_ZERO",
        "h2,WHITE_ZERO_BLACK_HALF",
        "z,BOTH_ZERO"
    })
    void AC_2_short_code_maps_to_its_library_outcome(String code, GameOutcome expected) {
        assertThat(ResultCode.parse(code)).contains(expected);
    }

    @ParameterizedTest
    @Tag("AC-2")
    @ValueSource(strings = {"", "x", "3", "f3", "11", "1-0", "dd"})
    void AC_2_unknown_code_is_rejected(String code) {
        assertThat(ResultCode.parse("1")).as("a known code is accepted").isPresent();

        Optional<Outcome> parsed = ResultCode.parse(code);

        assertThat(parsed).isEmpty();
    }
}

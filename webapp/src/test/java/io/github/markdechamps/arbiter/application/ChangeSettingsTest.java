package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.SettingsFrozenException;
import io.github.markdechamps.fideswiss.pairing.PairingSystems;
import io.github.markdechamps.fideswiss.tournament.Acceleration;
import io.github.markdechamps.fideswiss.tournament.ScoringScheme;
import io.github.markdechamps.fideswiss.tournament.SwissRulesEdition;
import io.github.markdechamps.fideswiss.tournament.TournamentSettings;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ChangeSettingsTest {
    private static final List<Function<TournamentSettings, TournamentSettings>> FROZEN_CHANGES = List.of(
            s -> s.with(PairingSystems.burstein()),
            s -> s.with(SwissRulesEdition.PRE_2026),
            s -> s.with(ScoringScheme.teams()),
            s -> s.with(Acceleration.baku()));

    @Test
    @Tag("AC-3")
    void AC_3_settings_are_refused_once_running_and_stay_unchanged() {
        Scenario s = new Scenario(7);
        s.request.execute();
        s.publish.execute();
        TournamentSettings before = s.log().settings();

        for (var change : FROZEN_CHANGES) {
            assertThatThrownBy(() -> s.settings.execute(change.apply(before)))
                    .isInstanceOf(SettingsFrozenException.class);
            assertThat(s.log().settings()).isEqualTo(before);
        }
    }

    @Test
    @Tag("AC-3")
    void AC_3_settings_stay_editable_while_preparing_even_with_a_proposed_round() {
        Scenario s = new Scenario(7);
        s.request.execute();
        TournamentSettings changed = s.log().settings().with(SwissRulesEdition.PRE_2026);

        s.settings.execute(changed);

        assertThat(s.log().settings()).isEqualTo(changed);
    }
}

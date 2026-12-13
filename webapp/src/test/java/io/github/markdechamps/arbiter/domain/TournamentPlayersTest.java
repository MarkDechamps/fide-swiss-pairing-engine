package io.github.markdechamps.arbiter.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerEdited;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRegistered;
import io.github.markdechamps.arbiter.domain.ArbiterAction.PlayerRemoved;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TournamentPlayersTest {
    private static final Instant T1 = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-01-01T10:05:00Z");
    private static final Instant T3 = Instant.parse("2026-01-01T10:10:00Z");

    private final Tournament tournament = Tournament.preparing();

    static PlayerDetails named(String name) {
        return new PlayerDetails(name, "", "", "", "", "", "", "");
    }

    static PlayerDetails rated(String name, String rating) {
        return new PlayerDetails(name, "", rating, "", "", "", "", "");
    }

    static PlayerDetails withFide(String name, String fideId) {
        return new PlayerDetails(name, fideId, "", "", "", "", "", "");
    }

    private static PlayerDetails full() {
        return new PlayerDetails("Ana Boric", "1234567", "2100", "FM", "CRO", "1990-05-17", "F", "ZSK Zagreb");
    }

    private List<String> names() {
        return tournament.players().stream().map(p -> p.details().name()).toList();
    }

    @Test
    @Tag("AC-1")
    void AC_1_register_lists_the_player_with_all_values_and_logs_PlayerRegistered() {
        tournament.register(full(), T1);

        assertThat(tournament.players()).hasSize(1);
        assertThat(playerAt(tournament, 0).details()).isEqualTo(full());
        assertThat(tournament.log()).hasSize(1);
        assertThat(tournament.log().get(0)).isInstanceOf(PlayerRegistered.class);
    }

    @Test
    @Tag("AC-1")
    void AC_1_register_with_only_a_name_is_accepted() {
        tournament.register(named("Solo"), T1);

        assertThat(names()).containsExactly("Solo");
    }

    @Test
    @Tag("AC-2")
    void AC_2_edit_changes_any_field_and_logs_PlayerEdited() {
        tournament.register(full(), T1);
        int id = playerAt(tournament, 0).id();
        PlayerDetails changed =
                new PlayerDetails("Ana B.", "7654321", "2200", "IM", "SLO", "1991-01-02", "M", "Ljubljana");

        tournament.edit(id, changed, T2);

        assertThat(tournament.players()).hasSize(1);
        assertThat(playerAt(tournament, 0).id()).isEqualTo(id);
        assertThat(playerAt(tournament, 0).details()).isEqualTo(changed);
        assertThat(tournament.log()).hasSize(2);
        assertThat(tournament.log().get(1)).isInstanceOf(PlayerEdited.class);
    }

    @Test
    @Tag("AC-2")
    void AC_2_remove_deletes_the_player_and_logs_PlayerRemoved() {
        tournament.register(named("A"), T1);
        tournament.register(named("B"), T2);
        int id = playerAt(tournament, 0).id();

        tournament.remove(id, T3);

        assertThat(tournament.players()).hasSize(1);
        assertThat(tournament.log()).hasSize(3);
        assertThat(tournament.log().get(2)).isInstanceOf(PlayerRemoved.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    @Tag("AC-3")
    void AC_3_blank_name_is_refused_on_the_name_field(String name) {
        assertRefused("name", () -> tournament.register(named(name), T1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-5", "12.5", "abc"})
    @Tag("AC-4")
    void AC_4_invalid_rating_is_refused_on_the_rating_field(String rating) {
        assertRefused("rating", () -> tournament.register(rated("A", rating), T1));
    }

    @Test
    @Tag("AC-5")
    void AC_5_fide_id_with_a_non_digit_is_refused_on_the_fideId_field() {
        assertRefused("fideId", () -> tournament.register(withFide("A", "12A45"), T1));
    }

    @Test
    @Tag("AC-6")
    void AC_6_duplicate_fide_id_is_refused_on_add() {
        tournament.register(withFide("A", "12345"), T1);

        assertRefused("fideId", () -> tournament.register(withFide("B", "12345"), T2));
        assertThat(tournament.players()).hasSize(1);
        assertThat(tournament.log()).hasSize(1);
    }

    @Test
    @Tag("AC-6")
    void AC_6_duplicate_fide_id_is_refused_on_edit() {
        tournament.register(withFide("A", "111"), T1);
        tournament.register(withFide("B", "222"), T2);
        Player b = playerAt(tournament, 1);

        assertRefused("fideId", () -> tournament.edit(b.id(), withFide("B", "111"), T3));
        assertThat(tournament.players()).contains(b);
        assertThat(tournament.log()).hasSize(2);
    }

    @Test
    @Tag("AC-6")
    void AC_6_editing_a_player_and_keeping_its_own_fide_id_is_accepted() {
        tournament.register(withFide("A", "111"), T1);
        int id = playerAt(tournament, 0).id();

        tournament.edit(id, withFide("A2", "111"), T2);

        assertThat(names()).containsExactly("A2");
    }

    @Test
    @Tag("AC-4")
    void AC_4_rating_zero_blank_rating_and_blank_fide_id_are_accepted() {
        tournament.register(rated("Zero", "0"), T1);
        tournament.register(named("Blank"), T2);

        assertThat(names()).containsExactlyInAnyOrder("Zero", "Blank");
    }

    @Test
    @Tag("AC-4")
    void AC_4_rating_2100_is_accepted() {
        tournament.register(rated("Rated", "2100"), T1);

        assertThat(names()).containsExactly("Rated");
    }

    @Test
    @Tag("AC-5")
    void AC_5_fide_id_1503014_and_a_blank_fide_id_are_accepted() {
        tournament.register(withFide("Digits", "1503014"), T1);
        tournament.register(withFide("Blank", ""), T2);

        assertThat(names()).containsExactlyInAnyOrder("Digits", "Blank");
    }

    @Test
    @Tag("AC-6")
    void AC_6_the_same_fide_id_in_a_different_tournament_is_accepted() {
        Tournament other = Tournament.preparing();
        tournament.register(withFide("A", "12345"), T1);

        other.register(withFide("A", "12345"), T1);

        assertThat(other.players()).hasSize(1);
    }

    @Test
    @Tag("AC-7")
    void AC_7_an_invalid_edit_changes_nothing_and_logs_nothing() {
        tournament.register(named("A"), T1);
        Player before = playerAt(tournament, 0);

        assertRefused("name", () -> tournament.edit(before.id(), named(""), T2));

        assertThat(tournament.players()).containsExactly(before);
        assertThat(tournament.log()).hasSize(1);
    }

    @Test
    @Tag("AC-8")
    void AC_8_players_are_ordered_by_rating_descending_then_name_ascending_unrated_last() {
        tournament.register(named("Aaron"), T1);
        tournament.register(rated("Zed", "1800"), T1);
        tournament.register(rated("Bea", "2000"), T1);
        tournament.register(rated("Abe", "1800"), T1);
        tournament.register(named("Zoe"), T1);
        tournament.register(rated("Nil", "0"), T1);

        assertThat(names()).containsExactly("Bea", "Abe", "Zed", "Nil", "Aaron", "Zoe");
    }

    @Test
    @Tag("AC-8")
    void AC_8_name_order_ignores_case() {
        tournament.register(rated("bob", "1500"), T1);
        tournament.register(rated("Alice", "1500"), T1);
        tournament.register(rated("Carl", "1500"), T1);

        assertThat(names()).containsExactly("Alice", "bob", "Carl");
    }

    @Test
    @Tag("AC-10")
    void AC_10_each_accepted_action_appends_one_entry_with_player_data_and_time() {
        tournament.register(named("A"), T1);
        Player a = playerAt(tournament, 0);
        tournament.edit(a.id(), named("A2"), T2);
        Player edited = playerAt(tournament, 0);
        tournament.remove(a.id(), T3);

        assertThat(tournament.log())
                .containsExactly(
                        new PlayerRegistered(T1, a), new PlayerEdited(T2, edited), new PlayerRemoved(T3, edited));
    }

    @Test
    @Tag("AC-10")
    void AC_10_a_refused_action_appends_nothing() {
        tournament.register(named("A"), T1);

        assertRefused("name", () -> tournament.register(named(""), T2));

        assertThat(tournament.log()).hasSize(1);
    }

    @Test
    @Tag("AC-10")
    void AC_10_replaying_the_log_gives_the_same_player_list() {
        tournament.register(rated("A", "1500"), T1);
        tournament.register(rated("B", "1600"), T1);
        tournament.register(named("C"), T1);
        tournament.edit(playerAt(tournament, 0).id(), rated("B2", "1400"), T2);
        tournament.remove(playerAt(tournament, 2).id(), T3);

        Tournament replayed = Tournament.replay(tournament.log());

        assertThat(tournament.players()).isNotEmpty();
        assertThat(replayed.players()).isEqualTo(tournament.players());
    }

    @ParameterizedTest
    @ValueSource(strings = {"RUNNING", "FINISHED"})
    @Tag("AC-11")
    void AC_11_register_edit_and_remove_are_refused_when_not_preparing(String lifecycle) {
        Tournament t = Tournament.inLifecycle(Lifecycle.valueOf(lifecycle));
        int someId = 1;

        assertThatThrownBy(() -> t.register(named("A"), T1)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> t.edit(someId, named("A"), T1)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> t.remove(someId, T1)).isInstanceOf(DomainException.class);
        assertThat(t.players()).isEmpty();
        assertThat(t.log()).isEmpty();
    }

    @Test
    @Tag("AC-11")
    void AC_11_a_running_tournament_with_a_player_keeps_it_unchanged_when_actions_are_refused() {
        Tournament preparing = Tournament.preparing();
        preparing.register(named("A"), T1);
        Tournament running = Tournament.replay(preparing.log());
        running = withLifecycle(running, Lifecycle.RUNNING);
        Player a = playerAt(preparing, 0);
        Tournament t = running;

        assertThat(t.lifecycle()).isEqualTo(Lifecycle.RUNNING);
        assertThatThrownBy(() -> t.edit(a.id(), named("B"), T2)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> t.remove(a.id(), T2)).isInstanceOf(DomainException.class);
        assertThat(t.players()).containsExactly(a);
        assertThat(t.log()).hasSize(1);
    }

    /** No transition to Running exists yet; a Running tournament with players only comes from a replayed log. */
    private static Tournament withLifecycle(Tournament t, Lifecycle lifecycle) {
        return Tournament.inLifecycle(lifecycle, t.log());
    }

    private static void assertRefused(String field, Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        InvalidPlayerException.class, e -> assertThat(e.field()).isEqualTo(field));
    }

    private static Player playerAt(Tournament t, int index) {
        assertThat(t.players()).hasSizeGreaterThan(index);
        return t.players().get(index);
    }
}

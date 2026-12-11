package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.tournament.ParticipantId;

/** A change the arbiter makes to a Proposed Round. Boards are numbered from 1. */
public sealed interface Adjustment {
    /** Exchanges the black players of two boards. */
    record SwapOpponents(int boardA, int boardB) implements Adjustment {}

    /** Gives white to the black player of the board and vice versa. */
    record SwapColours(int board) implements Adjustment {}

    /** The given player gets the bye; the previous bye holder takes that player's seat. */
    record ChangeBye(ParticipantId newBye) implements Adjustment {}
}

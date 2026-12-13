package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing.ProposedBoard;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** A change the arbiter makes to a Proposed Round. Boards are numbered from 1. */
public sealed interface Adjustment {
    /** The pairing that results from this change; throws IllegalArgumentException if it cannot be made. */
    ProposedPairing applyTo(ProposedPairing pairing);

    /** The Arbiter Action that records this change. */
    ActionType actionType();

    /** Exchanges the black players of two boards. */
    record SwapOpponents(int boardA, int boardB) implements Adjustment {
        @Override
        public ProposedPairing applyTo(ProposedPairing pairing) {
            List<ProposedBoard> boards = new ArrayList<>(pairing.boards());
            ProposedBoard a = boardAt(boards, boardA);
            ProposedBoard b = boardAt(boards, boardB);
            boards.set(boardA - 1, new ProposedBoard(a.white(), b.black()));
            boards.set(boardB - 1, new ProposedBoard(b.white(), a.black()));
            return ProposedPairing.of(boards, pairing.pairingAllocatedBye());
        }

        @Override
        public ActionType actionType() {
            return ActionType.OPPONENTS_SWAPPED;
        }
    }

    /** Gives white to the black player of the board and vice versa. */
    record SwapColours(int board) implements Adjustment {
        @Override
        public ProposedPairing applyTo(ProposedPairing pairing) {
            List<ProposedBoard> boards = new ArrayList<>(pairing.boards());
            ProposedBoard swapped = boardAt(boards, board);
            boards.set(board - 1, new ProposedBoard(swapped.black(), swapped.white()));
            return ProposedPairing.of(boards, pairing.pairingAllocatedBye());
        }

        @Override
        public ActionType actionType() {
            return ActionType.COLOURS_SWAPPED;
        }
    }

    /** The given player gets the bye; the previous bye holder takes that player's seat. */
    record ChangeBye(ParticipantId newBye) implements Adjustment {
        @Override
        public ProposedPairing applyTo(ProposedPairing pairing) {
            ParticipantId oldBye = pairing.pairingAllocatedBye()
                    .orElseThrow(() -> new IllegalArgumentException("This round has no bye to move"));
            List<ProposedBoard> boards = pairing.boards().stream()
                    .map(board -> new ProposedBoard(
                            board.white().equals(newBye) ? oldBye : board.white(),
                            board.black().equals(newBye) ? oldBye : board.black()))
                    .toList();
            if (boards.equals(pairing.boards())) {
                throw new IllegalArgumentException("The player is not on a board of this round");
            }
            return ProposedPairing.of(boards, Optional.of(newBye));
        }

        @Override
        public ActionType actionType() {
            return ActionType.BYE_CHANGED;
        }
    }

    private static ProposedBoard boardAt(List<ProposedBoard> boards, int number) {
        if (number < 1 || number > boards.size()) {
            throw new IllegalArgumentException("There is no board " + number);
        }
        return boards.get(number - 1);
    }
}

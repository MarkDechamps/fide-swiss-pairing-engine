package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.pairing.PairedBoard;
import io.github.markdechamps.fideswiss.pairing.RoundPairing;
import io.github.markdechamps.fideswiss.tournament.BoardNumber;
import io.github.markdechamps.fideswiss.tournament.Outcome;
import io.github.markdechamps.fideswiss.tournament.Round;
import io.github.markdechamps.fideswiss.tournament.RoundNumber;
import java.util.HashMap;
import java.util.Map;

/** A paired round whose results are still being entered; the library records it once every board has one. */
public record PendingRound(RoundPairing pairing, Map<BoardNumber, Outcome> outcomes) {

    public PendingRound {
        outcomes = Map.copyOf(outcomes);
    }

    public RoundNumber number() {
        return pairing.roundNumber();
    }

    public boolean hasBoard(BoardNumber board) {
        return pairing.boards().stream().map(PairedBoard::number).anyMatch(board::equals);
    }

    public PendingRound with(BoardNumber board, Outcome outcome) {
        var updated = new HashMap<>(outcomes);
        updated.put(board, outcome);
        return new PendingRound(pairing, updated);
    }

    public int boardsWithoutResult() {
        return pairing.boards().size() - outcomes.size();
    }

    public boolean isComplete() {
        return boardsWithoutResult() == 0;
    }

    public Round toRound() {
        return pairing.completedWith(outcomes);
    }
}

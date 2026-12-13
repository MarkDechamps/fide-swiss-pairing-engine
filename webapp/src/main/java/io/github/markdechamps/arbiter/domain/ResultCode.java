package io.github.markdechamps.arbiter.domain;

import io.github.markdechamps.fideswiss.tournament.GameOutcome;
import io.github.markdechamps.fideswiss.tournament.Outcome;
import java.util.Optional;

/** The short keyboard codes for the nine enterable outcomes, and how each outcome is displayed. */
public final class ResultCode {
    private ResultCode() {}

    public static Optional<Outcome> parse(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(
                switch (code) {
                    case "1" -> GameOutcome.WHITE_WINS;
                    case "d", "=" -> GameOutcome.DRAW;
                    case "0" -> GameOutcome.BLACK_WINS;
                    case "f1" -> GameOutcome.WHITE_WINS_BY_FORFEIT;
                    case "f2" -> GameOutcome.BLACK_WINS_BY_FORFEIT;
                    case "f0" -> GameOutcome.DOUBLE_FORFEIT;
                    case "h1" -> GameOutcome.WHITE_HALF_BLACK_ZERO;
                    case "h2" -> GameOutcome.WHITE_ZERO_BLACK_HALF;
                    case "z" -> GameOutcome.BOTH_ZERO;
                    default -> null;
                });
    }

    public static String display(Outcome outcome) {
        if (outcome instanceof GameOutcome game) {
            return switch (game) {
                case WHITE_WINS -> "1-0";
                case DRAW, ADJOURNED -> "½-½";
                case BLACK_WINS -> "0-1";
                case WHITE_WINS_BY_FORFEIT -> "+/-";
                case BLACK_WINS_BY_FORFEIT -> "-/+";
                case DOUBLE_FORFEIT -> "-/-";
                case WHITE_HALF_BLACK_ZERO -> "½-0";
                case WHITE_ZERO_BLACK_HALF -> "0-½";
                case BOTH_ZERO -> "0-0";
            };
        }
        return outcome.toString();
    }
}

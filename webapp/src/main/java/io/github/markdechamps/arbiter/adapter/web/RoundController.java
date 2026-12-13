package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.AdjustProposedRound;
import io.github.markdechamps.arbiter.application.AdjustmentResult;
import io.github.markdechamps.arbiter.application.PublishRound;
import io.github.markdechamps.arbiter.application.RepairRound;
import io.github.markdechamps.arbiter.application.RequestPairing;
import io.github.markdechamps.arbiter.application.UnpublishRound;
import io.github.markdechamps.arbiter.application.ViewTournament;
import io.github.markdechamps.arbiter.domain.Acknowledgement;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.domain.PairingRefusedException;
import io.github.markdechamps.arbiter.domain.RoundHasResultsException;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.pairing.Violation;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RoundController {
    private final ViewTournament view;
    private final RequestPairing requestPairing;
    private final AdjustProposedRound adjustProposedRound;
    private final PublishRound publishRound;
    private final UnpublishRound unpublishRound;
    private final RepairRound repairRound;

    public RoundController(
            ViewTournament view,
            RequestPairing requestPairing,
            AdjustProposedRound adjustProposedRound,
            PublishRound publishRound,
            UnpublishRound unpublishRound,
            RepairRound repairRound) {
        this.view = view;
        this.requestPairing = requestPairing;
        this.adjustProposedRound = adjustProposedRound;
        this.publishRound = publishRound;
        this.unpublishRound = unpublishRound;
        this.repairRound = repairRound;
    }

    @GetMapping("/round")
    public String show(Model model) {
        return page(model);
    }

    @PostMapping("/round/pairing")
    public String requestPairing(Model model) {
        requestPairing.execute();
        return page(model);
    }

    @PostMapping("/round/adjust")
    public String adjust(
            @RequestParam String type,
            @RequestParam(required = false) Integer board,
            @RequestParam(required = false) Integer boardA,
            @RequestParam(required = false) Integer boardB,
            @RequestParam(required = false) String bye,
            @RequestParam(defaultValue = "false") boolean acknowledge,
            @RequestParam(defaultValue = "") String reason,
            Model model) {
        Adjustment adjustment =
                switch (type) {
                    case "swap-opponents" -> new Adjustment.SwapOpponents(
                            required(boardA, "board A"), required(boardB, "board B"));
                    case "swap-colours" -> new Adjustment.SwapColours(required(board, "board"));
                    case "change-bye" -> new Adjustment.ChangeBye(ParticipantId.of(required(bye, "bye")));
                    default -> throw new IllegalArgumentException("Unknown change: " + type);
                };
        AdjustmentResult result = adjustProposedRound.execute(adjustment, new Acknowledgement(acknowledge, reason));
        model.addAttribute("checkResult", describe(result));
        if (!result.applied()) {
            model.addAttribute("error", "The change is not allowed. Give a reason to apply it anyway.");
        }
        return page(model);
    }

    @PostMapping("/round/publish")
    public String publish(Model model) {
        publishRound.execute();
        return page(model);
    }

    @PostMapping("/round/unpublish")
    public String unpublish(Model model) {
        unpublishRound.execute();
        return page(model);
    }

    @PostMapping("/round/repair")
    public String repair(Model model) {
        repairRound.execute();
        return page(model);
    }

    @ExceptionHandler({
        PairingRefusedException.class,
        RoundHasResultsException.class,
        IllegalStateException.class,
        IllegalArgumentException.class
    })
    public String refused(RuntimeException e, Model model) {
        model.addAttribute("error", e.getMessage());
        return page(model);
    }

    private static <T> T required(T value, String field) {
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("Fill in the " + field + " to make this change");
        }
        return value;
    }

    private static List<String> describe(AdjustmentResult result) {
        if (result.check().isLegal()) {
            return List.of("The change is legal");
        }
        return result.check().violations().stream().map(Violation::toString).toList();
    }

    private String page(Model model) {
        TournamentLog log = view.execute();
        model.addAttribute("lifecycle", Labels.of(log.lifecycle()));
        model.addAttribute("roundState", log.roundState().map(Labels::of).orElse(null));
        model.addAttribute("canRequest", log.roundState().isEmpty());
        model.addAttribute("boards", log.currentPairing().map(p -> boards(log, p)).orElse(List.of()));
        model.addAttribute(
                "bye",
                log.currentPairing()
                        .flatMap(ProposedPairing::pairingAllocatedBye)
                        .map(id -> name(log, id))
                        .orElse(null));
        return "round";
    }

    private static List<BoardRow> boards(TournamentLog log, ProposedPairing pairing) {
        List<BoardRow> rows = new ArrayList<>();
        for (ProposedPairing.ProposedBoard board : pairing.boards()) {
            rows.add(new BoardRow(rows.size() + 1, name(log, board.white()), name(log, board.black())));
        }
        return rows;
    }

    private static String name(TournamentLog log, ParticipantId id) {
        return log.tournament().participant(id).name().value();
    }

    public record BoardRow(int number, String white, String black) {}
}

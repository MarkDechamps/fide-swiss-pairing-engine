package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.NotFoundException;
import io.github.markdechamps.arbiter.application.RejectedException;
import io.github.markdechamps.arbiter.application.RunTournament;
import io.github.markdechamps.arbiter.application.UnknownResultCodeException;
import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.ResultCode;
import io.github.markdechamps.arbiter.domain.TournamentId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TournamentController {
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private final RunTournament run;

    public TournamentController(RunTournament run) {
        this.run = run;
    }

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<String> notFound(NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(RejectedException.class)
    ResponseEntity<String> rejected(RejectedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @GetMapping("/tournaments/new")
    public String newTournament() {
        return "new-tournament";
    }

    @PostMapping("/tournaments")
    public String create(@RequestParam String name, @RequestParam int rounds) {
        return "redirect:/tournaments/" + run.create(name, rounds).value();
    }

    @GetMapping("/tournaments/{id}")
    public String tournament(@PathVariable String id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("t", run.view(new TournamentId(id)));
        return "tournament";
    }

    @PostMapping("/tournaments/{id}/players")
    public String addPlayer(@PathVariable String id, @RequestParam String name, @RequestParam int rating) {
        run.addPlayer(new TournamentId(id), name, rating);
        return "redirect:/tournaments/" + id;
    }

    @PostMapping("/tournaments/{id}/rounds")
    public String pair(@PathVariable String id) {
        int round = run.pairNextRound(new TournamentId(id));
        return "redirect:/tournaments/" + id + "/rounds/" + round;
    }

    @GetMapping("/tournaments/{id}/rounds/{round}")
    public String round(
            @PathVariable String id, @PathVariable int round, @RequestParam(required = false) Integer focus,
            Model model) {
        return roundPage(id, round, null, model);
    }

    @PostMapping("/tournaments/{id}/rounds/{round}/boards/{board}/result")
    public String enter(
            @PathVariable String id, @PathVariable int round, @PathVariable int board,
            @RequestParam(defaultValue = "") String result, Model model, jakarta.servlet.http.HttpServletResponse response) {
        try {
            run.enterResult(new TournamentId(id), round, board, result.trim());
        } catch (UnknownResultCodeException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return roundPage(id, round, e.getMessage(), model);
        }
        return "redirect:/tournaments/" + id + "/rounds/" + round + "?focus=" + (board + 1);
    }

    @GetMapping("/tournaments/{id}/standings")
    public String standings(@PathVariable String id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("standings", run.standings(new TournamentId(id)));
        return "standings";
    }

    @GetMapping("/tournaments/{id}/log")
    public String log(@PathVariable String id, Model model) {
        List<CorrectionLogEntry> entries = run.log(new TournamentId(id));
        model.addAttribute("id", id);
        model.addAttribute("entries", entries.stream()
                .map(e -> new String[] {
                    TIME.format(e.at()), e.round().toString(), e.board().toString(),
                    ResultCode.display(e.oldResult()), ResultCode.display(e.newResult())
                })
                .toList());
        return "log";
    }

    @GetMapping("/tournaments/{id}/trf")
    public ResponseEntity<String> trf(@PathVariable String id) {
        String body = run.trf(new TournamentId(id));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tournament-" + id + ".trf\"")
                .contentType(new org.springframework.http.MediaType("text", "plain", java.nio.charset.StandardCharsets.UTF_8))
                .body(body);
    }

    private String roundPage(String id, int round, String error, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("r", run.round(new TournamentId(id), round));
        model.addAttribute("error", error);
        model.addAttribute("display", new Display());
        return "round";
    }

    /** Template helper for the display symbols. */
    public static final class Display {
        public String of(io.github.markdechamps.fideswiss.tournament.Outcome outcome) {
            return ResultCode.display(outcome);
        }
    }
}

package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.CreateTournament;
import io.github.markdechamps.arbiter.application.CreateTournamentCommand;
import io.github.markdechamps.arbiter.application.CreateTournamentResult;
import io.github.markdechamps.arbiter.application.NotFoundException;
import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.RejectedException;
import io.github.markdechamps.arbiter.application.RunTournament;
import io.github.markdechamps.arbiter.application.UnknownResultCodeException;
import io.github.markdechamps.arbiter.domain.TournamentId;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class TournamentController {
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private final RunTournament run;
    private final CreateTournament createTournament;
    private final ProfileCatalogue catalogue;
    private final TournamentRows rows;
    private final Clock clock;

    public TournamentController(
            RunTournament run,
            CreateTournament createTournament,
            ProfileCatalogue catalogue,
            TournamentRows rows,
            Clock clock) {
        this.run = run;
        this.createTournament = createTournament;
        this.catalogue = catalogue;
        this.rows = rows;
        this.clock = clock;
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
    public ModelAndView newForm() {
        LocalDate today = LocalDate.now(clock);
        return form("tournament-new", Map.of("startDate", today.toString(), "endDate", today.toString()), Map.of());
    }

    @PostMapping("/tournaments")
    public ModelAndView create(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String profile,
            @RequestParam(required = false) String rounds,
            @RequestParam(required = false) String open,
            @RequestHeader(name = "HX-Request", required = false) String htmx,
            HttpServletResponse response) {
        CreateTournamentResult result =
                createTournament.execute(new CreateTournamentCommand(name, startDate, endDate, profile, rounds));
        boolean fragment = htmx != null;
        if (result.errors().isEmpty()) {
            if (open != null) {
                TournamentId id = result.tournament().id();
                run.create(id, name, Integer.parseInt(rounds.strip()));
                return new ModelAndView("redirect:/tournaments/" + id.value(), HttpStatus.SEE_OTHER);
            }
            if (fragment) {
                return new ModelAndView("home :: list", "tournaments", rows.all());
            }
            response.setContentType("text/html");
            return new ModelAndView("redirect:/", HttpStatus.SEE_OTHER);
        }
        response.setStatus(422);
        Map<String, String> values = new HashMap<>();
        values.put("name", name);
        values.put("startDate", startDate);
        values.put("endDate", endDate);
        values.put("profile", profile);
        values.put("rounds", rounds);
        return form(fragment ? "tournament-form :: form" : "tournament-new", values, result.errors());
    }

    private ModelAndView form(String view, Map<String, String> values, Map<String, String> errors) {
        ModelAndView mv = new ModelAndView(view);
        mv.addObject("values", values);
        mv.addObject("errors", errors);
        mv.addObject("profiles", catalogue.profiles());
        return mv;
    }

    private static TournamentId tid(String id) {
        try {
            return new TournamentId(UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Unknown tournament " + id);
        }
    }

    @GetMapping("/tournaments/{id}")
    public String tournament(@PathVariable String id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("t", run.view(tid(id)));
        return "tournament";
    }

    @PostMapping("/tournaments/{id}/players")
    public String addPlayer(@PathVariable String id, @RequestParam String name, @RequestParam int rating) {
        run.addPlayer(tid(id), name, rating);
        return "redirect:/tournaments/" + id;
    }

    @PostMapping("/tournaments/{id}/rounds")
    public String pair(@PathVariable String id) {
        int round = run.pairNextRound(tid(id));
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
            run.enterResult(tid(id), round, board, result.trim());
        } catch (UnknownResultCodeException e) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return roundPage(id, round, e.getMessage(), model);
        }
        return "redirect:/tournaments/" + id + "/rounds/" + round + "?focus=" + (board + 1);
    }

    @GetMapping("/tournaments/{id}/standings")
    public String standings(@PathVariable String id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("standings", run.standings(tid(id)));
        return "standings";
    }

    @GetMapping("/tournaments/{id}/log")
    public String log(@PathVariable String id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("entries", run.log(tid(id)).stream()
                .map(e -> new String[] {
                    TIME.format(e.at()), Integer.toString(e.round()), Integer.toString(e.board()),
                    e.oldResult(), e.newResult()
                })
                .toList());
        return "log";
    }

    @GetMapping("/tournaments/{id}/trf")
    public ResponseEntity<String> trf(@PathVariable String id) {
        String body = run.trf(tid(id));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tournament-" + id + ".trf\"")
                .contentType(new org.springframework.http.MediaType("text", "plain", java.nio.charset.StandardCharsets.UTF_8))
                .body(body);
    }

    private String roundPage(String id, int round, String error, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("r", run.round(tid(id), round));
        model.addAttribute("error", error);
        return "round";
    }
}

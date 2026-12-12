package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.CreateTournament;
import io.github.markdechamps.arbiter.application.CreateTournamentCommand;
import io.github.markdechamps.arbiter.application.CreateTournamentResult;
import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class TournamentController {
    private final CreateTournament createTournament;
    private final ProfileCatalogue catalogue;
    private final TournamentRows rows;

    public TournamentController(CreateTournament createTournament, ProfileCatalogue catalogue, TournamentRows rows) {
        this.createTournament = createTournament;
        this.catalogue = catalogue;
        this.rows = rows;
    }

    @GetMapping("/tournaments/new")
    public ModelAndView newForm() {
        return form("tournament-new", Map.of(), Map.of());
    }

    @PostMapping("/tournaments")
    public ModelAndView create(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String profile,
            @RequestParam(required = false) String rounds,
            @RequestHeader(name = "HX-Request", required = false) String htmx,
            HttpServletResponse response) {
        CreateTournamentResult result =
                createTournament.execute(new CreateTournamentCommand(name, startDate, endDate, profile, rounds));
        boolean fragment = htmx != null;
        if (result.errors().isEmpty()) {
            if (fragment) {
                return new ModelAndView("home :: list", "tournaments", rows.all());
            }
            response.setContentType("text/html");
            return new ModelAndView("redirect:/", HttpStatus.SEE_OTHER);
        }
        response.setStatus(422);
        Map<String, String> values = new java.util.HashMap<>();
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
}

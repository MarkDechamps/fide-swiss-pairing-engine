package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.EditPlayer;
import io.github.markdechamps.arbiter.application.RegisterPlayer;
import io.github.markdechamps.arbiter.application.RemovePlayer;
import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.domain.DomainException;
import io.github.markdechamps.arbiter.domain.InvalidPlayerException;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.Tournament;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PlayersController {
    private static final String REDIRECT = "redirect:/players";

    private final TournamentPort tournaments;
    private final RegisterPlayer registerPlayer;
    private final EditPlayer editPlayer;
    private final RemovePlayer removePlayer;

    public PlayersController(
            TournamentPort tournaments, RegisterPlayer registerPlayer, EditPlayer editPlayer, RemovePlayer removePlayer) {
        this.tournaments = tournaments;
        this.registerPlayer = registerPlayer;
        this.editPlayer = editPlayer;
        this.removePlayer = removePlayer;
    }

    @GetMapping("/players")
    public String players(Model model) {
        return render(model, PlayerForm.empty(), -1, Map.of());
    }

    @PostMapping("/players")
    public String add(@ModelAttribute PlayerForm form, Model model) {
        try {
            registerPlayer.execute(form.toDetails());
            return REDIRECT;
        } catch (InvalidPlayerException e) {
            return render(model, form, -1, Map.of(e.field(), e.getMessage()));
        } catch (DomainException e) {
            return REDIRECT;
        }
    }

    @PostMapping("/players/{id}/edit")
    public String edit(@PathVariable int id, @ModelAttribute PlayerForm form, Model model) {
        try {
            editPlayer.execute(id, form.toDetails());
            return REDIRECT;
        } catch (InvalidPlayerException e) {
            return render(model, form, id, Map.of(e.field(), e.getMessage()));
        } catch (DomainException e) {
            return REDIRECT;
        }
    }

    @PostMapping("/players/{id}/remove")
    public String remove(@PathVariable int id) {
        try {
            removePlayer.execute(id);
        } catch (DomainException e) {
            // nothing changed; the screen shows the current state
        }
        return REDIRECT;
    }

    /** Shows the screen; the form values and errors belong to the add form, or to the edit form of {@code editedId}. */
    private String render(Model model, PlayerForm form, int editedId, Map<String, String> errors) {
        Tournament tournament = tournaments.current();
        model.addAttribute("preparing", tournament.lifecycle() == Lifecycle.PREPARING);
        model.addAttribute("players", tournament.players());
        model.addAttribute("form", form);
        model.addAttribute("editedId", editedId);
        model.addAttribute("errors", errors);
        model.addAttribute("noErrors", Map.of());
        model.addAttribute("blank", PlayerForm.empty());
        return "players";
    }
}

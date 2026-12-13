package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.ChangeSettings;
import io.github.markdechamps.arbiter.application.ViewTournament;
import io.github.markdechamps.arbiter.domain.Lifecycle;
import io.github.markdechamps.arbiter.domain.SettingsFrozenException;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.tournament.SwissPairingException;
import io.github.markdechamps.fideswiss.tournament.SwissRulesEdition;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SettingsController {
    private final ViewTournament view;
    private final ChangeSettings changeSettings;

    public SettingsController(ViewTournament view, ChangeSettings changeSettings) {
        this.view = view;
        this.changeSettings = changeSettings;
    }

    @GetMapping("/settings")
    public String show(Model model) {
        return page(model);
    }

    @PostMapping("/settings")
    public String change(@RequestParam SwissRulesEdition swissRulesEdition, Model model) {
        changeSettings.execute(view.execute().settings().with(swissRulesEdition));
        return page(model);
    }

    @ExceptionHandler({SettingsFrozenException.class, SwissPairingException.class})
    public String refused(RuntimeException e, Model model) {
        model.addAttribute("error", e.getMessage());
        return page(model);
    }

    private String page(Model model) {
        TournamentLog log = view.execute();
        model.addAttribute("editable", log.lifecycle() == Lifecycle.PREPARING);
        model.addAttribute("edition", log.settings().swissRulesEdition());
        model.addAttribute("editions", SwissRulesEdition.values());
        return "settings";
    }
}

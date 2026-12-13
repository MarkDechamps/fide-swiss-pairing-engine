package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.ViewTournament;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LogController {
    private final ViewTournament view;

    public LogController(ViewTournament view) {
        this.view = view;
    }

    @GetMapping("/log")
    public String show(Model model) {
        model.addAttribute("entries", view.execute().entries());
        return "log";
    }
}

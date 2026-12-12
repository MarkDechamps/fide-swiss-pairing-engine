package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.application.AppInfo;
import io.github.markdechamps.arbiter.application.GetAppInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final GetAppInfo getAppInfo;
    private final TournamentRows rows;

    public HomeController(GetAppInfo getAppInfo, TournamentRows rows) {
        this.getAppInfo = getAppInfo;
        this.rows = rows;
    }

    @GetMapping("/")
    public String home(Model model) {
        AppInfo info = getAppInfo.execute();
        model.addAttribute("appName", info.name().value());
        model.addAttribute("libraryVersion", info.libraryVersion().value());
        model.addAttribute("tournaments", rows.all());
        return "home";
    }
}

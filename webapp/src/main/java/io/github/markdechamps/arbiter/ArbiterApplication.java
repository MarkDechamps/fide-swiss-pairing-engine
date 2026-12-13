package io.github.markdechamps.arbiter;

import io.github.markdechamps.arbiter.adapter.persistence.InMemoryAppInfoAdapter;
import io.github.markdechamps.arbiter.application.AppInfoPort;
import io.github.markdechamps.arbiter.application.ClockPort;
import io.github.markdechamps.arbiter.application.CreateTournament;
import io.github.markdechamps.arbiter.application.EditPlayer;
import io.github.markdechamps.arbiter.application.RegisterPlayer;
import io.github.markdechamps.arbiter.application.RemovePlayer;
import io.github.markdechamps.arbiter.application.GetAppInfo;
import io.github.markdechamps.arbiter.application.ListTournaments;
import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.RunTournament;
import io.github.markdechamps.arbiter.application.TournamentLog;
import io.github.markdechamps.arbiter.application.TournamentPort;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ArbiterApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArbiterApplication.class, args);
    }

    @Bean
    AppInfoPort appInfoPort() {
        return new InMemoryAppInfoAdapter();
    }

    @Bean
    GetAppInfo getAppInfo(AppInfoPort port) {
        return new GetAppInfo(port);
    }

    @Bean
    ClockPort clockPort(Clock clock) {
        return clock::instant;
    }

    @Bean
    RegisterPlayer registerPlayer(TournamentPort tournaments, ClockPort clock, TournamentLog log) {
        return new RegisterPlayer(tournaments, clock, log);
    }

    @Bean
    EditPlayer editPlayer(TournamentPort tournaments, ClockPort clock, TournamentLog log) {
        return new EditPlayer(tournaments, clock, log);
    }

    @Bean
    RemovePlayer removePlayer(TournamentPort tournaments, ClockPort clock, TournamentLog log) {
        return new RemovePlayer(tournaments, clock, log);
    }

    @Bean
    RunTournament runTournament(TournamentRepository repository) {
        return new RunTournament(repository);

    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    CreateTournament createTournament(
            ProfileCatalogue catalogue, TournamentRepository repository, TournamentLog log, Clock clock) {
        return new CreateTournament(catalogue, repository, log, clock);
    }

    @Bean
    ListTournaments listTournaments(TournamentRepository repository) {
        return new ListTournaments(repository);
    }
}

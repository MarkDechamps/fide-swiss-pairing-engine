package io.github.markdechamps.arbiter;

import io.github.markdechamps.arbiter.adapter.persistence.InMemoryAppInfoAdapter;
import io.github.markdechamps.arbiter.adapter.persistence.InMemoryTournamentAdapter;
import io.github.markdechamps.arbiter.application.AppInfoPort;
import io.github.markdechamps.arbiter.application.GetAppInfo;
import io.github.markdechamps.arbiter.application.RunTournament;
import io.github.markdechamps.arbiter.application.TournamentRepository;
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
    TournamentRepository tournamentRepository() {
        return new InMemoryTournamentAdapter();
    }

    @Bean
    RunTournament runTournament(TournamentRepository repository) {
        return new RunTournament(repository);
    }
}

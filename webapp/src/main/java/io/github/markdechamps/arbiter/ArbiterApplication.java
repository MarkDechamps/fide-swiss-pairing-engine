package io.github.markdechamps.arbiter;

import io.github.markdechamps.arbiter.adapter.persistence.InMemoryAppInfoAdapter;
import io.github.markdechamps.arbiter.adapter.persistence.InMemoryTournamentRepository;
import io.github.markdechamps.arbiter.adapter.persistence.LibraryPairing;
import io.github.markdechamps.arbiter.application.AdjustProposedRound;
import io.github.markdechamps.arbiter.application.AppInfoPort;
import io.github.markdechamps.arbiter.application.ChangeSettings;
import io.github.markdechamps.arbiter.application.GetAppInfo;
import io.github.markdechamps.arbiter.application.PairingChecker;
import io.github.markdechamps.arbiter.application.PairingEngine;
import io.github.markdechamps.arbiter.application.PublishRound;
import io.github.markdechamps.arbiter.application.RepairRound;
import io.github.markdechamps.arbiter.application.RequestPairing;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.application.UnpublishRound;
import io.github.markdechamps.arbiter.application.ViewTournament;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.tournament.NumberOfRounds;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.time.Clock;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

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
    @Profile("!e2e")
    TournamentRepository tournamentRepository() {
        return new InMemoryTournamentRepository(
                TournamentLog.startingFrom(Tournament.of(List.of(), NumberOfRounds.of(5))));
    }

    @Bean
    LibraryPairing libraryPairing() {
        return new LibraryPairing();
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    RequestPairing requestPairing(TournamentRepository repository, PairingEngine engine, Clock clock) {
        return new RequestPairing(repository, engine, clock);
    }

    @Bean
    AdjustProposedRound adjustProposedRound(TournamentRepository repository, PairingChecker checker, Clock clock) {
        return new AdjustProposedRound(repository, checker, clock);
    }

    @Bean
    PublishRound publishRound(TournamentRepository repository, Clock clock) {
        return new PublishRound(repository, clock);
    }

    @Bean
    UnpublishRound unpublishRound(TournamentRepository repository, Clock clock) {
        return new UnpublishRound(repository, clock);
    }

    @Bean
    RepairRound repairRound(TournamentRepository repository, PairingEngine engine, Clock clock) {
        return new RepairRound(repository, engine, clock);
    }

    @Bean
    ChangeSettings changeSettings(TournamentRepository repository, Clock clock) {
        return new ChangeSettings(repository, clock);
    }

    @Bean
    ViewTournament viewTournament(TournamentRepository repository) {
        return new ViewTournament(repository);
    }
}
